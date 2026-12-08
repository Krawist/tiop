package com.tiop.feature.recipes.detail

import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.normalize.LineScalerImpl
import com.tiop.core.engine.nutrition.DailyNeedsImpl
import com.tiop.core.engine.nutrition.DishNutritionImpl
import com.tiop.core.engine.nutrition.NutrientStatusesImpl
import com.tiop.core.engine.nutrition.PortionNutritionRulesImpl
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RecipeRulesImplTest {
    private val ingredients = FakeIngredientRepository()

    // 2026-12-08 is a Tuesday.
    private val rules = RecipeRulesImpl(
        ingredients = ingredients,
        portions = PortionRulesImpl(),
        scaler = LineScalerImpl(),
        nutrition = PortionNutritionRulesImpl(
            nutrition = DishNutritionImpl(),
            needs = DailyNeedsImpl(),
            statuses = NutrientStatusesImpl(),
            clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
        ),
        clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class DetailOf {
        @Test
        fun `should give the quantities for the household, each person eating the user's portion`() {
            // given
            val recipe = recipe(text = "800 g rice", gramsPerPortion = 200.0)

            // when
            val detail = rules.detailOf(
                recipe = recipe,
                ingredients = emptyMap(),
                profile = profile(sportDays = emptySet()),
                overrides = emptyList(),
                household = Household(mealsPerDay = 1, people = 2),
            )

            // then
            // One meal a day makes a portion of 1.5: 800 g × 2 people × 1.5 / 4 servings of the recipe.
            detail.lines.map { it.amount } shouldContainExactly listOf("600 g")
            detail.people shouldBe 2
        }

        @Test
        fun `should give what one portion of the user brings, bigger on a sport day`() {
            // given
            val recipe = recipe(text = "800 g rice", gramsPerPortion = 200.0)

            // when
            val detail = rules.detailOf(
                recipe = recipe,
                ingredients = mapOf("my-ingredient-id" to rice()),
                profile = profile(sportDays = setOf(DayOfWeek.TUESDAY)),
                overrides = emptyList(),
                household = Household(mealsPerDay = 3, people = 1),
            )

            // then
            // 200 g a portion, a quarter more on a sport day: 250 g of rice at 130 kcal for 100 g.
            detail.nutrition.amounts[Nutrient.Energy].shouldNotBeNull() shouldBe (325.0 plusOrMinus 0.01)
        }
    }

    @Nested
    inner class IngredientsOf {
        @Test
        fun `should give the ingredients the lines are matched to`() = runTest {
            // given
            ingredients.save(listOf(rice()))

            // when
            val found = rules.ingredientsOf(recipe(text = "800 g rice", gramsPerPortion = 200.0))

            // then
            found.keys shouldContainExactly setOf("my-ingredient-id")
        }
    }

    /** Returns a recipe of four servings with one line, [text], matched to « my-ingredient-id ». */
    private fun recipe(text: String, gramsPerPortion: Double) = Recipe(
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
                text = text,
            ),
        ),
        steps = emptyList(),
        origins = emptyList(),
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

    /** Returns a partial profile with the given [sportDays]. */
    private fun profile(sportDays: Set<DayOfWeek>) = NutritionProfile(
        weightKg = null,
        heightCm = null,
        ageYears = null,
        sex = null,
        sportDays = sportDays,
        goal = NutritionGoal.Maintain,
        sendToHealthConnect = false,
    )
}
