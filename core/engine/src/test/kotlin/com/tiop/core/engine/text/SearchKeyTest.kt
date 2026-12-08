package com.tiop.core.engine.text

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class SearchKeyTest {
    @Nested
    inner class SearchKey {
        @ParameterizedTest
        @CsvSource("Ndolé, ndole", "CRÈME brûlée, creme brulee", "eru, eru")
        fun `should drop the case and the accents`(text: String, key: String) {
            // when
            val found = searchKey(text)

            // then
            found shouldBe key
        }
    }
}
