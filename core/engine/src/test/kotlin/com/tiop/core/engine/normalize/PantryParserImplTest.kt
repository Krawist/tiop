package com.tiop.core.engine.normalize

import com.tiop.core.engine.pantry.PantryFood
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class PantryParserImplTest {
    private val parser = PantryParserImpl()

    @Nested
    inner class FoodsIn {
        @Test
        fun `should find each food of a sentence, without the words around it`() {
            // given
            val aliases = listOf(
                alias(ingredientId = "my-ingredient-id-1", "œuf"),
                alias(ingredientId = "my-ingredient-id-2", "thon"),
                alias(ingredientId = "my-ingredient-id-3", "plantain"),
                alias(ingredientId = "my-ingredient-id-4", "tomate"),
            )

            // when
            val foods = parser.foodsIn(
                text = "Il y a des œufs, une boîte de thon, deux plantains mûrs et des tomates.",
                aliases = aliases,
            )

            // then
            foods shouldContainExactly listOf(
                PantryFood(ingredientId = "my-ingredient-id-1", label = "Œufs"),
                PantryFood(ingredientId = "my-ingredient-id-2", label = "Thon"),
                PantryFood(ingredientId = "my-ingredient-id-3", label = "Plantains mûrs"),
                PantryFood(ingredientId = "my-ingredient-id-4", label = "Tomates"),
            )
        }

        @Test
        fun `should give a food said twice once`() {
            // given
            val aliases = listOf(alias(ingredientId = "my-ingredient-id", "riz"))

            // when
            val foods = parser.foodsIn(text = "du riz et encore du riz", aliases = aliases)

            // then
            foods shouldContainExactly listOf(PantryFood(ingredientId = "my-ingredient-id", label = "Riz"))
        }

        @Test
        fun `should leave out what no alias knows`() {
            // given
            val aliases = listOf(alias(ingredientId = "my-ingredient-id", "riz"))

            // when
            val foods = parser.foodsIn(text = "un truc bizarre", aliases = aliases)

            // then
            foods.shouldBeEmpty()
        }
    }

    /** Returns the alias entry of the ingredient [ingredientId], known by [names]. */
    private fun alias(ingredientId: String, vararg names: String) = AliasEntry(
        ingredientId = ingredientId,
        names = names.toList(),
        densityGramsPerMl = null,
        pieceGrams = null,
        canGrams = null,
    )
}
