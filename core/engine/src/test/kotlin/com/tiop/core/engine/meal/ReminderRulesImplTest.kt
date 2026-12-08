package com.tiop.core.engine.meal

import com.tiop.core.engine.week.RhythmStat
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import java.time.DayOfWeek
import java.time.LocalTime
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ReminderRulesImplTest {
    private val rules = ReminderRulesImpl()

    @Nested
    inner class ShouldAskMorning {
        @Test
        fun `should ask when nothing is known for the day`() {
            // when
            val ask = rules.shouldAskMorning(mealsToday = 0, answered = false, leftoverCovers = false, rhythm = null)

            // then
            ask.shouldBeTrue()
        }

        @Test
        fun `should not ask once a meal is logged`() {
            // when
            val ask = rules.shouldAskMorning(mealsToday = 1, answered = false, leftoverCovers = false, rhythm = null)

            // then
            ask.shouldBeFalse()
        }

        @Test
        fun `should not ask twice a day`() {
            // when
            val ask = rules.shouldAskMorning(mealsToday = 0, answered = true, leftoverCovers = false, rhythm = null)

            // then
            ask.shouldBeFalse()
        }

        @Test
        fun `should not ask when a leftover covers the day`() {
            // when
            val ask = rules.shouldAskMorning(mealsToday = 0, answered = false, leftoverCovers = true, rhythm = null)

            // then
            ask.shouldBeFalse()
        }

        @Test
        fun `should not ask when the weekday almost always goes the same way`() {
            // given
            val rhythm = RhythmStat(
                weekday = DayOfWeek.MONDAY,
                cooked = 0.0,
                leftovers = 0.0,
                bought = 1.0,
                out = 0.0,
                days = 8,
            )

            // when
            val ask = rules.shouldAskMorning(mealsToday = 0, answered = false, leftoverCovers = false, rhythm = rhythm)

            // then
            ask.shouldBeFalse()
        }

        @Test
        fun `should ask when the weekday has nothing logged`() {
            // given
            val rhythm = RhythmStat(
                weekday = DayOfWeek.MONDAY,
                cooked = 0.0,
                leftovers = 0.0,
                bought = 0.0,
                out = 1.0,
                days = 8,
            )

            // when
            val ask = rules.shouldAskMorning(mealsToday = 0, answered = false, leftoverCovers = false, rhythm = rhythm)

            // then
            ask.shouldBeTrue()
        }

        @Test
        fun `should ask when the weekday has too few days to be sure`() {
            // given
            val rhythm = RhythmStat(
                weekday = DayOfWeek.MONDAY,
                cooked = 0.0,
                leftovers = 0.0,
                bought = 1.0,
                out = 0.0,
                days = 2,
            )

            // when
            val ask = rules.shouldAskMorning(mealsToday = 0, answered = false, leftoverCovers = false, rhythm = rhythm)

            // then
            ask.shouldBeTrue()
        }
    }

    @Nested
    inner class MealReminderTime {
        @Test
        fun `should keep the time the user set`() {
            // when
            val time = rules.mealReminderTime(set = LocalTime.of(12, 0), eatenAt = listOf(LocalTime.of(19, 0)))

            // then
            time.toString() shouldBe "12:00"
        }

        @Test
        fun `should suggest half an hour before the usual meal time`() {
            // given
            val eatenAt = listOf(12, 13, 14, 14, 14, 15, 20).map { LocalTime.of(it, 0) }

            // when
            val time = rules.mealReminderTime(set = null, eatenAt = eatenAt)

            // then
            time.toString() shouldBe "13:30"
        }

        @Test
        fun `should suggest at 13 30 with too few meals`() {
            // when
            val time = rules.mealReminderTime(set = null, eatenAt = listOf(LocalTime.of(19, 0)))

            // then
            time.toString() shouldBe "13:30"
        }
    }
}
