package com.tiop.core.engine.week

import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Mood
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

// Green vegetables at least every three days: on the third day without, Tiop is on alert.
private const val GREEN_EVERY_DAYS = 3

// Protein is checked on the last seven days, variety on the last three.
private const val PROTEIN_DAYS = 7L
private const val VARIETY_DAYS = 3L

/** Default implementation for [WeekJudge]. */
@Singleton
class WeekJudgeImpl @Inject constructor() : WeekJudge {
    override fun stateOf(meals: Collection<JudgedMeal>, today: LocalDate): WeekState {
        val main = meals.filter { it.origin != MealOrigin.Snack && !it.date.isAfter(today) }
        val lastGreen = main.filter { it.balance.green }.maxOfOrNull { it.date }
        val daysSinceGreen = lastGreen?.let { ChronoUnit.DAYS.between(it, today).toInt() }
        val lastWeek = main.filter { it.date.isAfter(today.minusDays(PROTEIN_DAYS)) }
        val withoutProtein = lastWeek.count { !it.balance.protein }
        val recent = meals.filter { it.date.isAfter(today.minusDays(VARIETY_DAYS)) && !it.date.isAfter(today) }
        // A dish eaten on two different days of the last three came back too soon.
        val repeated = recent.groupBy { it.dishId }.entries.firstOrNull { (_, eaten) ->
            eaten.map { it.date }.distinct().size > 1
        }?.key
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val thisWeek = main.filter { !it.date.isBefore(monday) }
        val remark = when {
            lastWeek.isEmpty() -> WeekRemark.Empty
            daysSinceGreen == null || daysSinceGreen >= GREEN_EVERY_DAYS -> WeekRemark.NoGreen(daysSinceGreen)
            withoutProtein > 0 -> WeekRemark.MissingProtein(withoutProtein)
            repeated != null -> WeekRemark.RepeatedDish(repeated)
            else -> WeekRemark.Balanced
        }
        return WeekState(
            daysSinceGreen = daysSinceGreen,
            mealsWithoutProtein = withoutProtein,
            recentDishes = recent.map { it.dishId }.toSet(),
            mainMeals = thisWeek.size,
            mealsWithGreen = thisWeek.count { it.balance.green },
            mood = when (remark) {
                WeekRemark.Empty -> Mood.Neutral
                is WeekRemark.NoGreen -> Mood.Alert
                is WeekRemark.MissingProtein, is WeekRemark.RepeatedDish -> Mood.Suggestion
                WeekRemark.Balanced -> Mood.Balanced
            },
            remark = remark,
        )
    }

    override fun balanceOf(meals: Collection<JudgedMeal>, day: LocalDate): DayBalance {
        val main = meals.filter { it.date == day && it.origin != MealOrigin.Snack }
        return when {
            main.isEmpty() -> DayBalance.Empty
            main.any { it.balance.green && it.balance.protein } -> DayBalance.Balanced
            main.any { it.balance.green || it.balance.protein } -> DayBalance.Partial
            else -> DayBalance.Unbalanced
        }
    }
}
