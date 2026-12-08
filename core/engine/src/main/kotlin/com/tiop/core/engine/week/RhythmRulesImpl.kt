package com.tiop.core.engine.week

import com.tiop.core.engine.meal.MealOrigin
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private const val DAYS_PER_WEEK = 7L

/** Default implementation for [RhythmRules]. */
@Singleton
class RhythmRulesImpl @Inject constructor() : RhythmRules {
    override fun statsOf(meals: Collection<JudgedMeal>, today: LocalDate, weeks: Int): List<RhythmStat> {
        val byDate = meals.groupBy { it.date }
        // The days before today only: today is not over.
        val days = (1..weeks * DAYS_PER_WEEK).map { today.minusDays(it) }
        return DayOfWeek.entries.map { weekday ->
            val kinds = days.filter { it.dayOfWeek == weekday }.map { kindOf(byDate[it].orEmpty()) }
            val count = kinds.size.coerceAtLeast(1).toDouble()
            RhythmStat(
                weekday = weekday,
                cooked = kinds.count { it == MealOrigin.Cooked } / count,
                leftovers = kinds.count { it == MealOrigin.Leftover } / count,
                bought = kinds.count { it == MealOrigin.Bought } / count,
                out = kinds.count { it == null } / count,
                days = kinds.size,
            )
        }
    }

    /** Returns how a day of [meals] was eaten: cooked, leftovers, bought, or `null` without a main meal. */
    private fun kindOf(meals: List<JudgedMeal>): MealOrigin? {
        val origins = meals.map { it.origin }.toSet()
        return listOf(MealOrigin.Cooked, MealOrigin.Leftover, MealOrigin.Bought).firstOrNull { it in origins }
    }
}
