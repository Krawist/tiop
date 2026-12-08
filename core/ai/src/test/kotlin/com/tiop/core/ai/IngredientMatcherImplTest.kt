package com.tiop.core.ai

import com.tiop.core.engine.model.Ingredient
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerifySequence
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class IngredientMatcherImplTest {
    private val claude = mockk<ClaudeClient>()
    private val matcher = IngredientMatcherImpl(claude = claude)

    @Nested
    inner class Pick {
        @Test
        fun `should give the food the model chose`() = runTest {
            // given
            val candidate1 = mockk<Ingredient> { every { name } returns "my-name-1" }
            val candidate2 = mockk<Ingredient> {
                every { name } returns "my-name-2"
                every { id } returns "my-id-2"
            }
            coEvery { claude.ask(any(), any(), IngredientPick::class.java) } returns IngredientPick(number = 2)

            // when
            val picked = matcher.pick(line = "my-line", candidates = listOf(candidate1, candidate2))

            // then
            picked shouldBe "my-id-2"
            coVerifySequence {
                claude.ask(
                    instructions = MATCH_INSTRUCTIONS,
                    prompt = "Line: my-line\nFoods:\n1. my-name-1\n2. my-name-2\n",
                    answerType = IngredientPick::class.java,
                )
            }
        }

        @ParameterizedTest
        @ValueSource(ints = [0, 2])
        fun `should give no food when the model chose none of the list`(number: Int) = runTest {
            // given
            val candidate = mockk<Ingredient> { every { name } returns "my-name" }
            coEvery { claude.ask(any(), any(), IngredientPick::class.java) } returns IngredientPick(number = number)

            // when
            val picked = matcher.pick(line = "my-line", candidates = listOf(candidate))

            // then
            picked.shouldBeNull()
        }

        @Test
        fun `should not ask the model without candidates`() = runTest {
            // when
            val picked = matcher.pick(line = "my-line", candidates = emptyList())

            // then
            picked.shouldBeNull()
            verify { claude wasNot Called }
        }
    }
}
