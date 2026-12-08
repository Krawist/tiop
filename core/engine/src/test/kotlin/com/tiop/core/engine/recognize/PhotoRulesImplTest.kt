package com.tiop.core.engine.recognize

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class PhotoRulesImplTest {
    private val rules = PhotoRulesImpl()

    @Nested
    inner class Closest {
        @Test
        fun `should give the dish of a photo that looks the same`() {
            // when
            val dish = rules.closest(
                hash = 0b1111L,
                examples = listOf("my-dish-id-1" to 0b1110L, "my-dish-id-2" to -1L),
            )

            // then
            dish shouldBe "my-dish-id-1"
        }

        @Test
        fun `should give no dish when two dishes look the same`() {
            // when
            val dish = rules.closest(hash = 0L, examples = listOf("my-dish-id-1" to 1L, "my-dish-id-2" to 2L))

            // then
            dish.shouldBeNull()
        }
    }
}
