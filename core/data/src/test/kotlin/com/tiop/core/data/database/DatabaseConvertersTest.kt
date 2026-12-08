package com.tiop.core.data.database

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import java.time.DayOfWeek
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class DatabaseConvertersTest {
    private val converters = DatabaseConverters()

    @Nested
    inner class DaysToText {
        @Test
        fun `should write the days in the order of the week`() {
            // when
            val text = converters.daysToText(setOf(DayOfWeek.FRIDAY, DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))

            // then
            text shouldBe "1,3,5"
        }

        @Test
        fun `should write no day as an empty text`() {
            // when
            val text = converters.daysToText(emptySet())

            // then
            text shouldBe ""
        }
    }

    @Nested
    inner class TextToDays {
        @Test
        fun `should read the days back`() {
            // when
            val days = converters.textToDays("1,3,7")

            // then
            days shouldContainExactlyInAnyOrder listOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY)
        }

        @Test
        fun `should read an empty text as no day`() {
            // when
            val days = converters.textToDays("")

            // then
            days.shouldBeEmpty()
        }
    }

    @Nested
    inner class Tags {
        @Test
        fun `should read back the tags it wrote`() {
            // given
            val tags = setOf("Rapide", "Plat, du jour")

            // when
            val read = converters.textToTags(converters.tagsToText(tags))

            // then
            read shouldContainExactlyInAnyOrder tags
        }

        @Test
        fun `should read an empty text as no tag`() {
            // when
            val tags = converters.textToTags("")

            // then
            tags.shouldBeEmpty()
        }
    }
}
