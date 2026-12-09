package com.tiop.feature.today

import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.place.PlaceSummary
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.nutrition.NutrientHighlight
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.tip.NutritionTip
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// « Vite fait, moins de 20 min »: a few dishes made in 20 minutes or less.
private const val QUICK_MINUTES = 20
private const val QUICK_COUNT = 6

// « À acheter près de toi » shows the two nearest places.
private const val NEARBY_COUNT = 2

/**
 * Reads what « Aujourd'hui » shows besides the suggestion and the week: the quick dishes, the places nearby, the tip
 * of the day and what the meals of [today] brought, from the [stores] with the [rules].
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class TodayPanelsReader(
    private val stores: TodayStores,
    private val rules: TodayRules,
    private val preferences: UserPreferencesRepository,
    private val review: WeekReview,
    private val today: LocalDate,
) {
    /** The [TodayPanels], again after each change. */
    val panels: Flow<TodayPanels> = combine(
        stores.readers.quick.quick(maxMinutes = QUICK_MINUTES, count = QUICK_COUNT),
        nearby(),
        tip(),
        energyToday(),
    ) { quick, nearby, tip, energy ->
        TodayPanels(quick = quick, nearby = nearby, tip = tip, energyToday = energy)
    }

    /**
     * Reads the dish of [dishId] and returns the nutrients that stand out in one portion of it against today's needs;
     * empty without a dish or when its nutrition is unknown.
     */
    fun highlightsOf(dishId: Flow<String?>): Flow<List<NutrientHighlight>> =
        dishId.distinctUntilChanged().flatMapLatest { id ->
            id?.let {
                stores.readers.nutrition.dish(dishId = it, userPortions = 1.0, date = today).map { report ->
                    report?.takeIf { found -> found.known }
                        ?.let { found -> rules.highlights.highlightsOf(found.nutrition) }
                        .orEmpty()
                }
            } ?: flowOf(emptyList())
        }

    /** Reads the places of the user's map and where the phone is, and returns the dishes of the nearest ones. */
    private fun nearby(): Flow<List<NearbyDish>> {
        // The places show at once; they are sorted again once the position is read, which takes a few seconds.
        val here = flow {
            emit(null)
            emit(stores.readers.location.current())
        }
        return combine(stores.places.summaries, here) { summaries, position ->
            nearbyOf(summaries = summaries, here = position)
        }
    }

    /**
     * Reads the [summaries] of the places and returns the last dish bought at each of the nearest to [here], or at
     * those visited last when the position is unknown.
     */
    private fun nearbyOf(summaries: Collection<PlaceSummary>, here: GeoPoint?): List<NearbyDish> = summaries
        .filter { it.dishes.isNotEmpty() }
        .map { summary ->
            summary to here?.let { rules.places.walkingMinutes(from = it, to = summary.place.position) }
        }
        .sortedWith(
            compareBy<Pair<PlaceSummary, Int?>, Int?>(nullsLast()) { it.second }
                .thenByDescending { it.first.visits.firstOrNull() },
        )
        .take(NEARBY_COUNT)
        .map { (summary, minutes) ->
            val dish = summary.dishes.first()
            NearbyDish(
                placeName = summary.place.name,
                dishName = dish.name,
                priceFcfa = dish.priceFcfa,
                minutes = minutes,
                closesAt = summary.place.closesAt,
            )
        }

    /**
     * Chooses the tip of the day from the week and keeps it as the last one shown, so the next opening shows another;
     * `null` until it is chosen.
     */
    private fun tip(): Flow<NutritionTip?> = flow {
        emit(null)
        val tip = rules.tips.tipOf(week = review.state.first(), last = preferences.lastTip.first())
        preferences.setLastTip(tip)
        emit(tip)
    }

    /** The kilocalories of the meals logged today; `null` before the first main meal or when unknown. */
    private fun energyToday(): Flow<Double?> = review.judgedMeals(1)
        .map { meals -> meals.any { it.date == today && it.origin != MealOrigin.Snack } }
        .distinctUntilChanged()
        .flatMapLatest { eaten ->
            if (eaten) {
                stores.readers.nutrition.day(today).map { it.nutrition.amounts[Nutrient.Energy] }
            } else {
                flowOf(null)
            }
        }
}
