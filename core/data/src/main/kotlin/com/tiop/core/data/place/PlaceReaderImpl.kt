package com.tiop.core.data.place

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.engine.place.PlaceRules
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// The last instant the database stores, as milliseconds: `Instant.MAX` does not fit in them.
private val LAST_INSTANT: Instant = Instant.ofEpochMilli(Long.MAX_VALUE)

/** Default implementation for [PlaceReader]. */
@Singleton
internal class PlaceReaderImpl @Inject constructor(
    places: PlaceRepository,
    meals: MealRepository,
    dishes: DishRepository,
    private val rules: PlaceRules,
    private val clock: Clock,
) : PlaceReader {
    // Every meal ever logged: a user logs a few a day, so a few thousand at most.
    override val summaries: Flow<List<PlaceSummary>> =
        combine(places.places, meals.mealsBetween(from = Instant.EPOCH, to = LAST_INSTANT), dishes.dishes) {
                known,
                eaten,
                catalogue,
            ->
            val names = catalogue.associate { it.id to it.name }
            val byPlace = eaten.filter { it.placeId != null }.groupBy { it.placeId }
            known.map { place ->
                val here = byPlace[place.id].orEmpty()
                PlaceSummary(
                    place = place,
                    dishes = rules.pricesOf(meals = here, zone = clock.zone).mapNotNull { price ->
                        names[price.dishId]?.let {
                            PricedDish(dishId = price.dishId, name = it, priceFcfa = price.priceFcfa, date = price.date)
                        }
                    },
                    visits = here.map { it.eatenAt }.sortedDescending(),
                )
            }
        }
}
