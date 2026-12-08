package com.tiop.core.engine.normalize

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class StepIngredientsImplTest {
    private val stepIngredients = StepIngredientsImpl()

    @Nested
    inner class LinesOf {
        @Test
        fun `should find the lines whose ingredient the step names, whatever its plural`() {
            // when
            val found = stepIngredients.linesOf(
                step = "Add the drained tuna and the spinach, then the tomato.",
                lines = listOf("200 g spaghetti", "1 can tuna", "1 handful spinach", "2 tomatoes"),
            )

            // then
            found shouldContainExactly listOf(1, 2, 3)
        }

        @Test
        fun `should find no line for a step that names no ingredient`() {
            // when
            val found = stepIngredients.linesOf(step = "Serve hot.", lines = listOf("200 g spaghetti", "1 can tuna"))

            // then
            found.shouldBeEmpty()
        }
    }
}
