package com.tiop.core.engine.text

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Nested
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

internal class TimeTextTest {
    @Nested
    inner class ParseTime {
        @ParameterizedTest
        @CsvSource("7:45,07:45", "07h45,07:45", "13 h 30,13:30", "7.45,07:45", "8h,08:00", "22,22:00")
        fun `should read the time as people write it`(text: String, time: String) {
            // when
            val found = parseTime(text)

            // then
            found.shouldNotBeNull().toString() shouldBe time
        }

        @ParameterizedTest
        @ValueSource(strings = ["", "25:00", "7:75", "bientôt"])
        fun `should refuse what is not a time`(text: String) {
            // when
            val found = parseTime(text)

            // then
            found.shouldBeNull()
        }
    }
}
