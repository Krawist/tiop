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

    @Nested
    inner class ParseTimeRange {
        @ParameterizedTest
        @CsvSource("14:00 - 17:00,14:00,17:00", "7h à 22h,07:00,22:00", "18:00 to 2:00,18:00,02:00")
        fun `should read the two times of a range`(text: String, from: String, to: String) {
            // when
            val found = parseTimeRange(text)

            // then
            val (start, end) = found.shouldNotBeNull()
            start.toString() shouldBe from
            end.toString() shouldBe to
        }

        @ParameterizedTest
        @ValueSource(strings = ["14:00", "14:00 - plus tard", "1 - 2 - 3"])
        fun `should refuse what is not a range`(text: String) {
            // when
            val found = parseTimeRange(text)

            // then
            found.shouldBeNull()
        }
    }
}
