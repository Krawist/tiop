package com.tiop.core.engine.product

import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.Nutrient
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ProductRulesImplTest {
    private val rules = ProductRulesImpl()

    @Nested
    inner class IngredientOf {
        @Test
        fun `should count the sugars of a biscuit as added`() {
            // when
            val ingredient = rules.ingredientOf(
                product(categories = listOf("en:snacks", "en:biscuits"), addedSugars = null),
            )

            // then
            ingredient.addedSugar.shouldBeTrue()
            ingredient.category shouldBe IngredientCategory.Sweet
            ingredient.sugars.shouldNotBeNull() shouldBe 30.0
        }

        @Test
        fun `should believe the added sugars the label tells`() {
            // when
            val ingredient = rules.ingredientOf(product(categories = listOf("en:yogurts"), addedSugars = 8.0))

            // then
            ingredient.addedSugar.shouldBeTrue()
            ingredient.sugars.shouldNotBeNull() shouldBe 8.0
        }

        @Test
        fun `should not count the sugars of a plain yogurt as added`() {
            // when
            val ingredient = rules.ingredientOf(
                product(categories = listOf("fr:yaourts", "en:yogurts"), addedSugars = null),
            )

            // then
            ingredient.addedSugar.shouldBeFalse()
            ingredient.category shouldBe IngredientCategory.Dairy
        }

        @Test
        fun `should name the ingredient after the barcode and keep one serving as its piece`() {
            // when
            val ingredient = rules.ingredientOf(product(categories = emptyList(), addedSugars = null))

            // then
            ingredient.id shouldBe "off-my-barcode"
            ingredient.pieceGrams.shouldNotBeNull() shouldBe 25.0
        }
    }

    /** Returns a product of the [categories], with 30 g of sugars per 100 g and a serving of 25 g. */
    private fun product(categories: List<String>, addedSugars: Double?) = PackagedProduct(
        barcode = "my-barcode",
        name = "my-name",
        per100g = mapOf(Nutrient.Energy to 480.0),
        sugars = 30.0,
        addedSugars = addedSugars,
        servingGrams = 25.0,
        categories = categories,
    )
}
