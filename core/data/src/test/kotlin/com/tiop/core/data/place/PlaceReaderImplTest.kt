package com.tiop.core.data.place

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.meal.FakeMealRepository
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import com.tiop.core.engine.place.PlaceRulesImpl
import io.kotest.matchers.collections.shouldContainExactly
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class PlaceReaderImplTest {
    private val places = FakePlaceRepository()
    private val meals = FakeMealRepository()
    private val dishes = FakeDishRepository()
    private val reader = PlaceReaderImpl(
        places = places,
        meals = meals,
        dishes = dishes,
        rules = PlaceRulesImpl(),
        clock = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class Summaries {
        @Test
        fun `should give each place its dishes with their last price and its visits`() = runTest {
            // given
            places.save(
                Place(
                    id = "my-place-id",
                    name = "my-name",
                    position = GeoPoint(latitude = 3.848, longitude = 11.502),
                    opensAt = null,
                    closesAt = null,
                    toTry = false,
                ),
            )
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Poisson braisé"))
            meals.save(meal(id = "my-id-1", eatenAt = "2026-12-01T12:00:00Z", placeId = "my-place-id", price = 2000))
            meals.save(meal(id = "my-id-2", eatenAt = "2026-12-02T12:00:00Z", placeId = "my-place-id", price = 2500))
            meals.save(meal(id = "my-id-3", eatenAt = "2026-12-03T12:00:00Z", placeId = null, price = 1000))

            // when
            val summary = reader.summaries.first().single()

            // then
            summary.dishes shouldContainExactly listOf(
                PricedDish(
                    dishId = "my-dish-id",
                    name = "Poisson braisé",
                    priceFcfa = 2500,
                    date = LocalDate.parse("2026-12-02"),
                ),
            )
            summary.visits shouldContainExactly listOf(
                Instant.parse("2026-12-02T12:00:00Z"),
                Instant.parse("2026-12-01T12:00:00Z"),
            )
        }
    }

    /** Returns the dish « my-dish-id » bought at [placeId] at [eatenAt] for [price]. */
    private fun meal(id: String, eatenAt: String, placeId: String?, price: Int) = MealLog(
        id = id,
        dishId = "my-dish-id",
        eatenAt = Instant.parse(eatenAt),
        portions = 1.0,
        origin = MealOrigin.Bought,
        cookedBy = null,
        placeId = placeId,
        priceFcfa = price,
        photoUri = null,
        healthRecordId = "my-health-record-id",
        healthSentAt = null,
    )

    /** Returns the dish [id] named [name], without lines. */
    private fun recipe(id: String, name: String) = Recipe(
        dish = Dish(
            id = id,
            name = name,
            servings = 4,
            prepMinutes = null,
            keepsDays = 1,
            tags = emptySet(),
            area = null,
            category = null,
            bought = true,
            photoUrl = null,
            videoUrl = null,
            userEdited = false,
            userRemoved = false,
        ),
        ingredients = emptyList(),
        steps = emptyList(),
        origins = emptyList(),
    )
}
