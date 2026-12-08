package com.tiop.core.engine.merge

import com.tiop.core.engine.model.Recipe
import java.text.Normalizer
import javax.inject.Inject
import javax.inject.Singleton

// Words that do not tell one dish from another, such as « easy » in « Easy ndolé recipe ».
private val QuietWords = setOf(
    "a", "and", "authentic", "best", "classic", "de", "du", "easy", "et", "facile", "homemade", "la", "le", "maison",
    "quick", "recette", "recipe", "rapide", "simple", "style", "the", "traditional", "traditionnel", "traditionnelle",
)

// Names whose words differ by at most this many letters are close, such as « jollof rice » and « jolof rice ».
private const val NAME_LETTERS_APART = 2

// Names this short must be the same: « soup » and « soya » are not one dish.
private const val SHORT_NAME_LETTERS = 6

// The main ingredients are the heaviest lines of a recipe.
private const val MAIN_INGREDIENTS = 5

// Two recipes share « most » of their main ingredients when more than half of the smaller list is in both.
private const val SHARED_SHARE = 0.5

/** Default implementation for [RecipeMerger]. Public so that the tools can use it. */
@Singleton
class RecipeMergerImpl @Inject constructor() : RecipeMerger {
    override fun merge(recipes: List<Recipe>, refused: Collection<Set<String>>): MergedRecipes {
        val groups = groupsOf(recipes = recipes, refused = refused.toSet())
        val merged = groups.map { group -> group.sortedByDescending(::completeness).let { it.first() to it.drop(1) } }
        val byPrimary = merged.associate { (primary, others) ->
            primary.dish.id to primary.copy(origins = primary.origins + others.flatMap { it.origins })
        }
        val mergedAway = merged.flatMap { (_, others) -> others.map { it.dish.id } }.toSet()
        return MergedRecipes(
            recipes = recipes.filter { it.dish.id !in mergedAway }.map { byPrimary[it.dish.id] ?: it },
            merges = merged.filter { (_, others) -> others.isNotEmpty() }.map { (primary, others) ->
                RecipeMerge(primaryId = primary.dish.id, mergedIds = others.map { it.dish.id })
            },
        )
    }

    /**
     * Returns the [recipes] in groups of the same dish, each recipe in one group; a pair in [refused] is never
     * linked directly.
     */
    private fun groupsOf(recipes: List<Recipe>, refused: Set<Set<String>>): Collection<List<Recipe>> {
        val keys = recipes.map { nameWords(it.dish.name) }
        val mains = recipes.map(::mainIngredients)
        val parents = IntArray(recipes.size) { it }
        for (first in recipes.indices) {
            for (second in first + 1 until recipes.size) {
                val linked = recipes[first].mergeable() &&
                    recipes[second].mergeable() &&
                    setOf(recipes[first].dish.id, recipes[second].dish.id) !in refused &&
                    namesClose(keys[first], keys[second]) &&
                    shareMost(mains[first], mains[second])
                if (linked) parents[rootOf(parents, first)] = rootOf(parents, second)
            }
        }
        return recipes.indices.groupBy { rootOf(parents, it) }.values.map { group -> group.map(recipes::get) }
    }

    /** Returns whether the recipe may be merged: one of the user's never is. */
    private fun Recipe.mergeable(): Boolean = origins.none { it.source == RecipeMerger.USER_SOURCE }

    /** Returns the words of a dish [name] that tell the dish, without accents, case nor order. */
    private fun nameWords(name: String): String = Normalizer.normalize(name.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("""\p{M}"""), "")
        .split(Regex("""[^a-z0-9]+"""))
        .filter { it.isNotEmpty() && it !in QuietWords }
        .sorted()
        .joinToString(" ")

    /** Returns whether the name words [first] and [second] are the same, or a few letters apart for long names. */
    private fun namesClose(first: String, second: String): Boolean = first.isNotEmpty() &&
        (
            first == second ||
                minOf(first.length, second.length) >= SHORT_NAME_LETTERS &&
                lettersApart(first, second) <= NAME_LETTERS_APART
            )

    /** Returns how many letters must be added, removed or changed to turn [first] into [second]. */
    private fun lettersApart(first: String, second: String): Int {
        var previous = IntArray(second.length + 1) { it }
        first.forEachIndexed { i, a ->
            val current = IntArray(second.length + 1)
            current[0] = i + 1
            second.forEachIndexed { j, b ->
                current[j + 1] = minOf(previous[j + 1] + 1, current[j] + 1, previous[j] + if (a == b) 0 else 1)
            }
            previous = current
        }
        return previous[second.length]
    }

    /** Returns the IDs of the heaviest matched ingredients of the [recipe]. */
    private fun mainIngredients(recipe: Recipe): Set<String> = recipe.ingredients
        .filter { it.ingredientId != null && (it.gramsPerPortion ?: 0.0) > 0.0 }
        .sortedByDescending { it.gramsPerPortion }
        .mapNotNull { it.ingredientId }
        .distinct()
        .take(MAIN_INGREDIENTS)
        .toSet()

    /** Returns whether more than half of the smaller of [first] and [second] is in both. */
    private fun shareMost(first: Set<String>, second: Set<String>): Boolean {
        val smaller = minOf(first.size, second.size)
        return smaller > 0 && first.intersect(second).size > smaller * SHARED_SHARE
    }

    /** Returns how complete the [recipe] is: lines with an ingredient and grams, steps, photo and time. */
    private fun completeness(recipe: Recipe): Int =
        recipe.ingredients.count { it.ingredientId != null && it.gramsPerPortion != null } +
            recipe.steps.size +
            listOfNotNull(recipe.dish.photoUrl, recipe.dish.prepMinutes).size
}

/** Returns the root of the group of [index] in the [parents] of a union-find. */
private fun rootOf(parents: IntArray, index: Int): Int =
    generateSequence(index) { parents[it].takeIf { parent -> parent != it } }.last()
