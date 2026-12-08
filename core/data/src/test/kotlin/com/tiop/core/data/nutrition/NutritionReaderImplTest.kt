package com.tiop.core.data.nutrition

import com.tiop.core.data.activity.FakeActivityReader
import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.meal.FakeMealRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.nutrition.DailyNeedsImpl
import com.tiop.core.engine.nutrition.DishNutritionImpl
import com.tiop.core.engine.nutrition.NutrientStatusesImpl
import com.tiop.core.engine.nutrition.PortionNutritionRulesImpl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class NutritionReaderImplTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-08T18:00:00Z"), ZoneOffset.UTC)
    private val dishes = FakeDishRepository()
    private val ingredients = FakeIngredientRepository()
    private val meals = FakeMealRepository()
    private val profiles = FakeNutritionProfileRepository()
    private val needs = NeedsReaderImpl(
        profiles = profiles,
        activity = FakeActivityReader(),
        needs = DailyNeedsImpl(),
        clock = Clock.fixed(Instant.parse("2026-12-08T18:00:00Z"), ZoneOffset.UTC),
    )
    private val reader = NutritionReaderImpl(
        dishes = dishes,
        ingredients = ingredients,
        meals = meals,
        profiles = profiles,
        rules = NutritionRules(
            dish = DishNutritionImpl(),
            portion = PortionNutritionRulesImpl(nutrition = DishNutritionImpl(), statuses = NutrientStatusesImpl()),
            portions = MealPortionsImpl(
                preferences = FakeUserPreferencesRepository(),
                needs = needs,
                rules = PortionRulesImpl(),
            ),
            needs = needs,
        ),
        clock = clock,
    )

    @Nested
    inner class DishOf {
        @Test
        fun `should give the nutrition of the user's portion, bigger with one meal a day`() = runTest {
            // given
            ingredients.save(listOf(rice()))
            dishes.saveRecipe(recipe(gramsPerPortion = 100.0))

            // when
            val report = reader.dish(dishId = "my-dish-id", userPortions = 1.0, date = LocalDate.parse("2026-12-08"))
                .first().shouldNotBeNull()

            // then
            // One meal a day: a portion of 1.5 standard portions, 150 g of rice at 130 kcal for 100 g.
            report.nutrition.amounts[Nutrient.Energy].shouldNotBeNull() shouldBe (195.0 plusOrMinus 0.01)
            report.known.shouldBeTrue()
        }

        @Test
        fun `should say the nutrition of a dish without lines is unknown`() = runTest {
            // given
            dishes.saveRecipe(recipe(gramsPerPortion = 100.0).copy(ingredients = emptyList()))

            // when
            val report = reader.dish(dishId = "my-dish-id", userPortions = 1.0, date = LocalDate.parse("2026-12-08"))
                .first().shouldNotBeNull()

            // then
            report.known.shouldBeFalse()
        }
    }

    @Nested
    inner class Day {
        @Test
        fun `should add up the meals of the day`() = runTest {
            // given
            ingredients.save(listOf(rice()))
            dishes.saveRecipe(recipe(gramsPerPortion = 100.0))
            meals.save(meal(id = "my-id-1", eatenAt = "2026-12-08T12:00:00Z"))
            meals.save(meal(id = "my-id-2", eatenAt = "2026-12-08T19:00:00Z"))
            meals.save(meal(id = "my-id-3", eatenAt = "2026-12-07T19:00:00Z"))

            // when
            val report = reader.day(LocalDate.parse("2026-12-08")).first()

            // then
            report.meals.map { it.name } shouldContainExactly listOf("my-name", "my-name")
            report.nutrition.amounts[Nutrient.Energy].shouldNotBeNull() shouldBe (390.0 plusOrMinus 0.01)
            report.sentAt.shouldBeNull()
        }
    }

    /** Returns the meal « my-dish-id » of one usual portion, eaten at [eatenAt]. */
    private fun meal(id: String, eatenAt: String) = MealLog(
        id = id,
        dishId = "my-dish-id",
        eatenAt = Instant.parse(eatenAt),
        portions = 1.0,
        origin = MealOrigin.Cooked,
        cookedBy = null,
        placeId = null,
        priceFcfa = null,
        photoUri = null,
        healthRecordId = "my-health-record-id-$id",
        healthSentAt = null,
    )

    /** Returns rice with its energy only. */
    private fun rice() = Ingredient(
        id = "my-ingredient-id",
        name = "my-name",
        category = IngredientCategory.Starch,
        nutrients = mapOf(Nutrient.Energy to 130.0),
        sugars = null,
        addedSugar = false,
        densityGramsPerMl = null,
        pieceGrams = null,
        source = IngredientSource.Fao,
        sourceCode = null,
    )

    /** Returns the dish « my-dish-id » of one line of rice, [gramsPerPortion] a standard portion. */
    private fun recipe(gramsPerPortion: Double) = Recipe(
        dish = Dish(
            id = "my-dish-id",
            name = "my-name",
            servings = 4,
            prepMinutes = null,
            keepsDays = 1,
            tags = emptySet(),
            area = null,
            category = null,
            bought = false,
            photoUrl = null,
            videoUrl = null,
            userEdited = false,
            userRemoved = false,
        ),
        ingredients = listOf(
            DishIngredient(
                ingredientId = "my-ingredient-id",
                gramsPerPortion = gramsPerPortion,
                preparation = null,
                text = "my-text",
            ),
        ),
        steps = emptyList(),
        origins = emptyList(),
    )
}
