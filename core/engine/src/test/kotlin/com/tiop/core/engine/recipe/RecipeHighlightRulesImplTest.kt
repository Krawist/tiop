package com.tiop.core.engine.recipe

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.nutrition.PortionNutrition
import com.tiop.core.engine.week.MealBalance
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RecipeHighlightRulesImplTest {
    private val rules = RecipeHighlightRulesImpl()

    @Nested
    inner class HighlightOf {
        @Test
        fun `should warn of too much fat before anything else`() {
            // given
            val nutrition = PortionNutrition(
                amounts = mapOf(Nutrient.Energy to 900.0),
                zones = emptyMap(),
                statuses = mapOf(Nutrient.Fat to NutrientStatus.Excess, Nutrient.Protein to NutrientStatus.Good),
            )

            // when
            val highlight = rules.highlightOf(
                nutrition = nutrition,
                balance = MealBalance(green = true, protein = true),
                minutes = 10,
            )

            // then
            highlight shouldBe RecipeHighlight.MuchFat
        }

        @Test
        fun `should say a recipe is good in protein`() {
            // given
            val nutrition = PortionNutrition(
                amounts = mapOf(Nutrient.Energy to 900.0),
                zones = emptyMap(),
                statuses = mapOf(Nutrient.Protein to NutrientStatus.Good),
            )

            // when
            val highlight = rules.highlightOf(
                nutrition = nutrition,
                balance = MealBalance(green = true, protein = true),
                minutes = 60,
            )

            // then
            highlight shouldBe RecipeHighlight.GoodProtein
        }

        @Test
        fun `should say a recipe with green vegetables is good in vegetables`() {
            // given
            val nutrition = PortionNutrition(amounts = emptyMap(), zones = emptyMap(), statuses = emptyMap())

            // when
            val highlight = rules.highlightOf(
                nutrition = nutrition,
                balance = MealBalance(green = true, protein = false),
                minutes = 60,
            )

            // then
            highlight shouldBe RecipeHighlight.GoodVegetables
        }

        @Test
        fun `should say a quick recipe is quick when nothing stands out`() {
            // given
            val nutrition =
                PortionNutrition(amounts = mapOf(Nutrient.Energy to 500.0), zones = emptyMap(), statuses = emptyMap())

            // when
            val highlight = rules.highlightOf(
                nutrition = nutrition,
                balance = MealBalance(green = false, protein = false),
                minutes = 15,
            )

            // then
            highlight shouldBe RecipeHighlight.Quick
        }

        @Test
        fun `should say a slow recipe without vegetables lacks them`() {
            // given
            val nutrition =
                PortionNutrition(amounts = mapOf(Nutrient.Energy to 500.0), zones = emptyMap(), statuses = emptyMap())

            // when
            val highlight = rules.highlightOf(
                nutrition = nutrition,
                balance = MealBalance(green = false, protein = false),
                minutes = 60,
            )

            // then
            highlight shouldBe RecipeHighlight.FewVegetables
        }

        @Test
        fun `should say nothing of a slow recipe whose nutrition is unknown`() {
            // given
            val nutrition =
                PortionNutrition(amounts = mapOf(Nutrient.Energy to null), zones = emptyMap(), statuses = emptyMap())

            // when
            val highlight = rules.highlightOf(
                nutrition = nutrition,
                balance = MealBalance(green = false, protein = false),
                minutes = 60,
            )

            // then
            highlight.shouldBeNull()
        }
    }
}
