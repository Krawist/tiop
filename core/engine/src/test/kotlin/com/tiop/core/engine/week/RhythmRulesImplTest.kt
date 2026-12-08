package com.tiop.core.engine.week

import com.tiop.core.engine.meal.MealOrigin
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class RhythmRulesImplTest {
    private val rules = RhythmRulesImpl()

    @Nested
    inner class StatsOf {
        @Test
        fun `should share the days of the week between cooked, leftovers, bought and out`() {
            // given
            // 2026-12-13 is a Sunday: the four Saturdays before are the 12th, 5th, 28 and 21 November.
            val meals = listOf(
                meal(date = "2026-12-12", origin = MealOrigin.Cooked),
                meal(date = "2026-12-12", origin = MealOrigin.Bought),
                meal(date = "2026-12-05", origin = MealOrigin.Leftover),
                meal(date = "2026-11-28", origin = MealOrigin.Bought),
            )

            // when
            val stats = rules.statsOf(meals = meals, today = LocalDate.parse("2026-12-13"), weeks = 4)

            // then
            stats.single { it.weekday == DayOfWeek.SATURDAY } shouldBeEqualToComparingFields RhythmStat(
                weekday = DayOfWeek.SATURDAY,
                cooked = 0.25,
                leftovers = 0.25,
                bought = 0.25,
                out = 0.25,
                days = 4,
            )
        }
    }

    /** Returns a meal of [origin] on [date]. */
    private fun meal(date: String, origin: MealOrigin) = JudgedMeal(
        date = LocalDate.parse(date),
        dishId = "my-dish-id",
        origin = origin,
        balance = MealBalance(green = false, protein = false),
    )
}
