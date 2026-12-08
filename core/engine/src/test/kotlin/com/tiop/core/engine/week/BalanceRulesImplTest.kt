package com.tiop.core.engine.week

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class BalanceRulesImplTest {
    private val rules = BalanceRulesImpl()

    @Nested
    inner class BalanceOf {
        @Test
        fun `should find greens and protein from the categories of the ingredients`() {
            // when
            val balance = rules.balanceOf(
                lines = listOf(line(id = "my-id-1", grams = 80.0), line(id = "my-id-2", grams = 120.0)),
                ingredients = mapOf(
                    "my-id-1" to ingredient(id = "my-id-1", category = IngredientCategory.LeafyGreen),
                    "my-id-2" to ingredient(id = "my-id-2", category = IngredientCategory.Fish),
                ),
            )

            // then
            balance shouldBeEqualToComparingFields MealBalance(green = true, protein = true)
        }

        @Test
        fun `should not count a pinch of a vegetable`() {
            // when
            val balance = rules.balanceOf(
                lines = listOf(line(id = "my-id", grams = 2.0)),
                ingredients = mapOf("my-id" to ingredient(id = "my-id", category = IngredientCategory.Vegetable)),
            )

            // then
            balance shouldBeEqualToComparingFields MealBalance(green = false, protein = false)
        }
    }

    /** Returns a line of [grams] a portion of the ingredient [id]. */
    private fun line(id: String, grams: Double) =
        DishIngredient(ingredientId = id, gramsPerPortion = grams, preparation = null, text = "my-text")

    /** Returns an ingredient of [category], without nutrients. */
    private fun ingredient(id: String, category: IngredientCategory) = Ingredient(
        id = id,
        name = "my-name",
        category = category,
        nutrients = emptyMap(),
        sugars = null,
        addedSugar = false,
        densityGramsPerMl = null,
        pieceGrams = null,
        source = IngredientSource.Fao,
        sourceCode = null,
    )
}
