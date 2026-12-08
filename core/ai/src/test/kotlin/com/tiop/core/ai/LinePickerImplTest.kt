package com.tiop.core.ai

import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.normalize.IngredientCandidates
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.maps.shouldContainExactly
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerifySequence
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class LinePickerImplTest {
    private val keys = mockk<AiKeyRepository>()
    private val ingredients = mockk<IngredientRepository>()
    private val candidates = mockk<IngredientCandidates>()
    private val matcher = mockk<IngredientMatcher>()
    private val picker = LinePickerImpl(
        keys = keys,
        ingredients = ingredients,
        candidates = candidates,
        matcher = matcher,
    )

    @Nested
    inner class Picks {
        @Test
        fun `should give the food the model chose among those sharing words with the name`() = runTest {
            // given
            val food1 = mockk<Ingredient> { every { id } returns "my-id-1" }
            val food2 = mockk<Ingredient> { every { id } returns "my-id-2" }
            coEvery { keys.claudeKey() } returns "my-key"
            coEvery { ingredients.search("smoked", any()) } returns listOf(food1)
            coEvery { ingredients.search("mackerel", any()) } returns listOf(food1, food2)
            every { candidates.find(any(), any(), any()) } returns listOf(food2)
            coEvery { matcher.pick(any(), any()) } returns "my-id-2"

            // when
            val picks = picker.picks(listOf("smoked mackerel"))

            // then
            picks shouldContainExactly mapOf("smoked mackerel" to "my-id-2")
            coVerifySequence {
                keys.claudeKey()
                ingredients.search(text = "smoked", limit = 20)
                ingredients.search(text = "mackerel", limit = 20)
                candidates.find(name = "smoked mackerel", ingredients = listOf(food1, food2), limit = 10)
                matcher.pick(line = "smoked mackerel", candidates = listOf(food2))
            }
        }

        @Test
        fun `should leave the names unmatched without a key`() = runTest {
            // given
            coEvery { keys.claudeKey() } returns null

            // when
            val picks = picker.picks(listOf("smoked mackerel"))

            // then
            picks.shouldBeEmpty()
            coVerifySequence { keys.claudeKey() }
            verify { matcher wasNot Called }
        }
    }
}
