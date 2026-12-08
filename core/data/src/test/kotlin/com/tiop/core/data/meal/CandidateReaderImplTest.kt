package com.tiop.core.data.meal

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.place.FakePlaceReader
import com.tiop.core.data.place.PlaceSummary
import com.tiop.core.data.place.PricedDish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import com.tiop.core.engine.place.PlaceRulesImpl
import com.tiop.core.engine.suggest.BuyOption
import com.tiop.core.engine.week.BalanceRulesImpl
import com.tiop.core.engine.week.MealBalance
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CandidateReaderImplTest {
    private val dishes = FakeDishRepository()
    private val ingredients = FakeIngredientRepository()
    private val places = FakePlaceReader()
    private val reader = CandidateReaderImpl(
        dishes = dishes,
        ingredients = ingredients,
        balance = BalanceRulesImpl(),
        places = places,
        placeRules = PlaceRulesImpl(),
        clock = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class Candidates {
        @Test
        fun `should tell what each dish brings and whether its nutrition is known`() = runTest {
            // given
            ingredients.save(
                listOf(
                    Ingredient(
                        id = "my-ingredient-id",
                        name = "my-name",
                        category = IngredientCategory.Fish,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = null,
                    ),
                ),
            )
            dishes.saveRecipe(
                recipe(id = "my-dish-id-1").copy(
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = "my-ingredient-id",
                            gramsPerPortion = 150.0,
                            preparation = null,
                            text = "my-text-1",
                        ),
                        DishIngredient(
                            ingredientId = null,
                            gramsPerPortion = 0.0,
                            preparation = null,
                            text = "my-text-2",
                        ),
                    ),
                ),
            )
            dishes.saveRecipe(
                recipe(id = "my-dish-id-2").copy(
                    ingredients = listOf(
                        DishIngredient(
                            ingredientId = null,
                            gramsPerPortion = null,
                            preparation = null,
                            text = "my-text-3",
                        ),
                    ),
                ),
            )

            // when
            val candidates = reader.candidates.first().associateBy { it.summary.dish.id }

            // then
            val fish = candidates.getValue("my-dish-id-1")
            fish.balance shouldBeEqualToComparingFields MealBalance(green = false, protein = true)
            fish.nutritionKnown.shouldBeTrue()
            candidates.getValue("my-dish-id-2").nutritionKnown.shouldBeFalse()
        }
    }

    @Nested
    inner class BuyOptions {
        @Test
        fun `should give the dishes of the places open now, the cheapest first`() = runTest {
            // given
            places.summaries.value = listOf(
                PlaceSummary(
                    place = place(id = "my-place-id-1", opensAt = "11:00", closesAt = "22:00"),
                    dishes = listOf(
                        PricedDish(
                            dishId = "my-dish-id",
                            name = "my-name",
                            priceFcfa = 2000,
                            date = LocalDate.parse("2026-12-01"),
                        ),
                    ),
                    visits = emptyList(),
                ),
                PlaceSummary(
                    place = place(id = "my-place-id-2", opensAt = null, closesAt = null),
                    dishes = listOf(
                        PricedDish(
                            dishId = "my-dish-id",
                            name = "my-name",
                            priceFcfa = 1500,
                            date = LocalDate.parse("2026-12-02"),
                        ),
                    ),
                    visits = emptyList(),
                ),
                PlaceSummary(
                    place = place(id = "my-place-id-3", opensAt = "18:00", closesAt = "23:00"),
                    dishes = listOf(
                        PricedDish(
                            dishId = "my-dish-id",
                            name = "my-name",
                            priceFcfa = 1000,
                            date = LocalDate.parse("2026-12-03"),
                        ),
                    ),
                    visits = emptyList(),
                ),
            )

            // when
            val options = reader.buyOptions.first()

            // then
            options shouldContainExactly listOf(
                BuyOption(dishId = "my-dish-id", placeId = "my-place-id-2", priceFcfa = 1500),
                BuyOption(dishId = "my-dish-id", placeId = "my-place-id-1", priceFcfa = 2000),
            )
        }
    }

    /** Returns the place [id], open from [opensAt] to [closesAt] when they are given. */
    private fun place(id: String, opensAt: String?, closesAt: String?) = Place(
        id = id,
        name = "my-name",
        position = GeoPoint(latitude = 3.87, longitude = 11.52),
        opensAt = opensAt?.let(LocalTime::parse),
        closesAt = closesAt?.let(LocalTime::parse),
        toTry = false,
    )
}
