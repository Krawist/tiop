package com.tiop.core.data.pantry

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.meal.recipe
import com.tiop.core.data.nutrition.FakeNeedsReader
import com.tiop.core.data.nutrition.MealPortions
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.nutrition.DishNutritionImpl
import com.tiop.core.engine.nutrition.NutrientStatusesImpl
import com.tiop.core.engine.nutrition.PortionNutritionRulesImpl
import com.tiop.core.engine.pantry.PantryItem
import com.tiop.core.engine.pantry.PantryRulesImpl
import com.tiop.core.engine.recipe.RecipeHighlightRulesImpl
import com.tiop.core.engine.week.BalanceRulesImpl
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RecipeInsightReaderImplTest {
    private val dishes = FakeDishRepository()
    private val pantry = FakePantryRepository()
    private val reader = RecipeInsightReaderImpl(
        dishes = dishes,
        pantry = pantry,
        needs = FakeNeedsReader(),
        ingredients = FakeIngredientRepository(),
        rules = RecipeInsightRules(
            pantry = PantryRulesImpl(),
            nutrition = DishNutritionImpl(),
            portions = PortionNutritionRulesImpl(nutrition = DishNutritionImpl(), statuses = NutrientStatusesImpl()),
            balance = BalanceRulesImpl(),
            highlights = RecipeHighlightRulesImpl(),
            mealPortions = object : MealPortions {
                override suspend fun standardPortions(userPortions: Double, date: LocalDate): Double = userPortions
            },
        ),
        clock = Clock.fixed(Instant.parse("2026-12-09T12:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class Insights {
        @Test
        fun `should count the main ingredients the fridge lacks`() = runTest {
            // given
            dishes.saveRecipe(
                recipe(id = "my-dish-id").copy(
                    ingredients = listOf(line("my-ingredient-id-1"), line("my-ingredient-id-2")),
                ),
            )
            pantry.save(listOf(PantryItem(ingredientId = "my-ingredient-id-1", label = "my-label", present = true)))

            // when
            val insights = reader.insights.first()

            // then
            insights.getValue("my-dish-id").missing shouldBe 1
        }

        @Test
        fun `should tell nothing of the fridge while it is empty`() = runTest {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id").copy(ingredients = listOf(line("my-ingredient-id"))))

            // when
            val insights = reader.insights.first()

            // then
            insights.getValue("my-dish-id").missing.shouldBeNull()
        }
    }

    /** Returns a line of 100 g of the ingredient [ingredientId]. */
    private fun line(ingredientId: String) =
        DishIngredient(ingredientId = ingredientId, gramsPerPortion = 100.0, preparation = null, text = ingredientId)
}
