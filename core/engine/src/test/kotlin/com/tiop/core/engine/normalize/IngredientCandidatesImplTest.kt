package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class IngredientCandidatesImplTest {
    private val candidates = IngredientCandidatesImpl()

    @Nested
    inner class Find {
        @Test
        fun `should list first the foods that share the most words`() {
            // given
            val ingredients = listOf(
                ingredient(id = "my-id-1", name = "Mackerel, raw"),
                ingredient(id = "my-id-2", name = "Beef, smoked and dried"),
                ingredient(id = "my-id-3", name = "Mackerel, smoked"),
                ingredient(id = "my-id-4", name = "Rice, white"),
            )

            // when
            val found = candidates.find(name = "smoked mackerels", ingredients = ingredients, limit = 10)

            // then
            found.map { it.id } shouldContainExactly listOf("my-id-3", "my-id-1", "my-id-2")
        }

        @Test
        fun `should keep no more foods than the limit`() {
            // given
            val ingredients = listOf(
                ingredient(id = "my-id-1", name = "Fish, dried"),
                ingredient(id = "my-id-2", name = "Fish, smoked"),
            )

            // when
            val found = candidates.find(name = "fish", ingredients = ingredients, limit = 1)

            // then
            found.map { it.id } shouldContainExactly listOf("my-id-1")
        }

        @Test
        fun `should not match on words that say nothing of the food`() {
            // given
            val ingredients = listOf(ingredient(id = "my-id-1", name = "Tomato, fresh"))

            // when
            val found = candidates.find(name = "fresh dragon fruit", ingredients = ingredients, limit = 10)

            // then
            found.shouldBeEmpty()
        }

        /** Returns a vegetable of the given [id] and [name], without nutrients. */
        private fun ingredient(id: String, name: String) = Ingredient(
            id = id,
            name = name,
            category = IngredientCategory.Vegetable,
            nutrients = emptyMap(),
            sugars = null,
            addedSugar = false,
            densityGramsPerMl = null,
            pieceGrams = null,
            source = IngredientSource.Fao,
            sourceCode = null,
        )
    }
}
