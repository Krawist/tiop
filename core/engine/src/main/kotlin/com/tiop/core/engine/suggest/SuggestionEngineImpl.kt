package com.tiop.core.engine.suggest

import com.tiop.core.engine.catalogue.ExclusionRules
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.text.searchKey
import javax.inject.Inject
import javax.inject.Singleton

private const val ALTERNATIVES = 3

// The weights of the score: what the week needs first, then what makes the day easy.
private const val GREENS_DUE = 4
private const val PROTEIN = 2
private const val PROTEIN_MISSING = 2
private const val CUISINE = 1
private const val QUICK_DAY = 2
private const val NUTRITION_KNOWN = 1

// Each line of a dish that uses a food the user has adds this much, up to three lines.
private const val AVAILABLE_LINE = 2
private const val AVAILABLE_LINES = 3

// Green vegetables are due from the second day without.
private const val GREENS_DUE_DAYS = 2

// A day the user cooks less than this often counts as a busy day, which a quick dish suits.
private const val RARELY_COOKED = 0.3
private const val QUICK_MINUTES = 30

// A dish to buy comes first on a day to buy: a busy day, or a day the user buys at least this often. On other days,
// cooking comes first.
private const val OFTEN_BOUGHT = 0.5
private const val BUY_DAY = 3
private const val COOK_DAY_BUY = -1

// The areas of the catalogue that count as West African.
private val WestAfricanAreas = setOf(
    "beninese", "burkinabe", "cameroonian", "gambian", "ghanaian", "guinean", "ivorian", "liberian", "malian",
    "nigerian", "nigerien", "senegalese", "sierra leonean", "togolese",
)

/** Default implementation for [SuggestionEngine]. */
@Singleton
class SuggestionEngineImpl @Inject constructor(private val exclusions: ExclusionRules) : SuggestionEngine {
    override fun suggest(input: SuggestionInput): Suggestions? {
        val leftover = input.leftovers.minByOrNull { it.goodUntil }
        val ranked = rank(input)
        val leftoverSuggestion = leftover?.let {
            Suggestion(
                dishId = it.dishId,
                kind = SuggestionKind.Leftover,
                reason = SuggestionReason.Leftover,
                minutes = null,
            )
        }
        val cooked = ranked.filter { it.dishId != leftover?.dishId }
        val main = leftoverSuggestion ?: cooked.firstOrNull()
        return main?.let {
            Suggestions(main = it, alternatives = cooked.filter { other -> other != it }.take(ALTERNATIVES))
        }
    }

    /** Returns the dishes of the [input] to cook or to buy today, the best first, as suggestions. */
    private fun rank(input: SuggestionInput): List<Suggestion> {
        val cooked = input.candidates
            .filter { candidate -> !candidate.summary.dish.bought && fits(candidate = candidate, input = input) }
            .map { candidate ->
                val suggestion = Suggestion(
                    dishId = candidate.summary.dish.id,
                    kind = SuggestionKind.Cook,
                    reason = reasonOf(candidate = candidate, input = input),
                    minutes = candidate.summary.dish.prepMinutes,
                )
                Scored(suggestion = suggestion, score = scoreOf(candidate = candidate, input = input))
            }
        return (cooked + bought(input))
            .sortedWith(
                compareByDescending<Scored> { it.score }
                    // Same score: an order of the day, the same all day, different the next day.
                    .thenBy { (it.suggestion.dishId + input.date).hashCode() }
                    .thenBy { it.suggestion.dishId },
            )
            .map { it.suggestion }
    }

    /** Returns the dishes of the [input] the user can buy, one place for each, with their scores. */
    private fun bought(input: SuggestionInput): List<Scored> {
        val candidates = input.candidates.associateBy { it.summary.dish.id }
        // A day to buy: little time, or a day the user often buys.
        val buyDay = busyDay(input) || (input.rhythm?.bought ?: 0.0) >= OFTEN_BOUGHT
        return input.buyOptions.distinctBy { it.dishId }.mapNotNull { option ->
            candidates[option.dishId]?.takeIf { fits(candidate = it, input = input) }?.let { candidate ->
                val reason = reasonOf(candidate = candidate, input = input)
                val suggestion = Suggestion(
                    dishId = option.dishId,
                    kind = SuggestionKind.Buy,
                    // Bought, a dish is ready at once: on a day to buy, that is why it is suggested.
                    reason = if (buyDay && reason == SuggestionReason.Variety) SuggestionReason.Quick else reason,
                    minutes = null,
                    buy = option,
                )
                val bonus = if (buyDay) BUY_DAY else COOK_DAY_BUY
                Scored(suggestion = suggestion, score = scoreOf(candidate = candidate, input = input) + bonus)
            }
        }
    }

    /**
     * Returns whether the [candidate] may be suggested: no food kept out, not eaten in the last three days, and within
     * the time the user has when it is known.
     */
    private fun fits(candidate: SuggestionCandidate, input: SuggestionInput): Boolean {
        val dish = candidate.summary.dish
        val minutes = dish.prepMinutes
        return dish.id !in input.week.recentDishes &&
            (input.minutes == null || minutes == null || minutes <= input.minutes) &&
            exclusions.brokenBy(ingredients = candidate.summary.ingredients, exclusions = input.exclusions).isEmpty()
    }

    /** Returns the score of the [candidate] for the [input]: the higher, the better it suits the day. */
    private fun scoreOf(candidate: SuggestionCandidate, input: SuggestionInput): Int {
        val dish = candidate.summary.dish
        val balance = candidate.balance
        return listOf(
            GREENS_DUE.takeIf { balance.green && greensDue(input) },
            PROTEIN.takeIf { balance.protein },
            PROTEIN_MISSING.takeIf { balance.protein && input.week.mealsWithoutProtein > 0 },
            CUISINE.takeIf { inCuisine(area = dish.area, cuisine = input.cuisine) },
            QUICK_DAY.takeIf { busyDay(input) && (dish.prepMinutes ?: Int.MAX_VALUE) <= QUICK_MINUTES },
            NUTRITION_KNOWN.takeIf { candidate.nutritionKnown },
            AVAILABLE_LINE * linesWithAvailable(candidate = candidate, available = input.available),
        ).sumOf { it ?: 0 }
    }

    /** Returns how many lines of the [candidate], up to three, use a food the user said they have. */
    private fun linesWithAvailable(candidate: SuggestionCandidate, available: List<String>): Int {
        val foods = available.map(::searchKey).filter { it.isNotBlank() }
        return candidate.summary.ingredients
            .count { line -> searchKey(line.text).let { text -> foods.any { it in text } } }
            .coerceAtMost(AVAILABLE_LINES)
    }

    /** Returns why the [candidate] is suggested, the most pressing reason it answers first. */
    private fun reasonOf(candidate: SuggestionCandidate, input: SuggestionInput): SuggestionReason = when {
        candidate.balance.green && greensDue(input) -> SuggestionReason.Greens
        candidate.balance.protein && input.week.mealsWithoutProtein > 0 -> SuggestionReason.Protein
        busyDay(
            input,
        ) &&
            (candidate.summary.dish.prepMinutes ?: Int.MAX_VALUE) <= QUICK_MINUTES -> SuggestionReason.Quick
        else -> SuggestionReason.Variety
    }

    /** Returns whether green vegetables are due: none logged, or none for two days. */
    private fun greensDue(input: SuggestionInput): Boolean =
        input.week.daysSinceGreen?.let { it >= GREENS_DUE_DAYS } ?: true

    /** Returns whether the day leaves little time: little time said, or a day the user rarely cooks. */
    private fun busyDay(input: SuggestionInput): Boolean =
        input.minutes?.let { it <= QUICK_MINUTES } ?: ((input.rhythm?.cooked ?: 1.0) < RARELY_COOKED)

    /**
     * A suggestion with its score.
     *
     * @property suggestion The suggestion.
     * @property score How well it suits the day: the higher, the better.
     */
    private data class Scored(val suggestion: Suggestion, val score: Int)

    /** Returns whether a dish of [area] is of the user's base [cuisine]. */
    private fun inCuisine(area: String?, cuisine: Cuisine?): Boolean {
        val key = area?.lowercase()
        return when (cuisine) {
            Cuisine.Cameroonian -> key == "cameroonian"
            Cuisine.WestAfrican -> key in WestAfricanAreas
            Cuisine.International, null -> false
        }
    }
}
