package com.tiop.core.engine.plan

import com.tiop.core.engine.suggest.SuggestionEngine
import com.tiop.core.engine.suggest.SuggestionKind
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

// A day the user cooks less often than this eats the leftovers of the day before.
private const val RARELY_COOKED = 0.5
private const val TWO_DAYS = 2

/** Default implementation for [WeekPlanner], through the [engine] of the daily suggestion. */
@Singleton
class WeekPlannerImpl @Inject constructor(private val engine: SuggestionEngine) : WeekPlanner {
    override fun plan(input: PlanInput): List<PlannedDay> {
        var leftover = input.suggestion.leftovers.minByOrNull { it.goodUntil }?.let { it.dishId to it.goodUntil }
        val recent = input.suggestion.week.recentDishes.toMutableSet()
        return input.days.mapIndexed { index, date ->
            val next = input.days.getOrNull(index + 1)
            val stillGood = leftover?.takeIf { (_, until) -> !until.isBefore(date) }?.first
            val day = dayOf(input = input, date = date, leftover = stillGood, recent = recent)
            if (day.kind == PlanKind.Leftover && day.dishId == stillGood) leftover = null
            day.dishId?.let { recent += it }
            next?.takeIf { coversNext(input = input, day = day, next = it) }?.let {
                leftover = day.dishId?.let { dishId -> dishId to next }
                day.copy(days = TWO_DAYS)
            } ?: day
        }
    }

    /**
     * Returns the day [date]: what was eaten, what the user chose, the [leftover] dish still good, or the suggestion
     * of the day without the [recent] dishes. Only the user says that someone else cooks: a day without a meal logged
     * may as well be a day not logged.
     */
    private fun dayOf(input: PlanInput, date: LocalDate, leftover: String?, recent: Set<String>): PlannedDay =
        input.eaten[date]?.let { day(date = date, kind = PlanKind.Eaten, dishId = it) }
            ?: input.choices[date]?.let { day(date = date, kind = it.kind, dishId = it.dishId, chosen = true) }
            ?: leftover?.let { day(date = date, kind = PlanKind.Leftover, dishId = it) }
            ?: suggested(input = input, date = date, recent = recent)

    /**
     * Returns whether the dish cooked on [day] covers the [next] day too: it keeps two days or more, nothing is logged
     * or chosen that day, and the user rarely cooks on that day of the week.
     */
    private fun coversNext(input: PlanInput, day: PlannedDay, next: LocalDate): Boolean {
        val keeps = input.suggestion.candidates.firstOrNull {
            it.summary.dish.id == day.dishId
        }?.summary?.dish?.keepsDays
        val cooked = input.rhythm.firstOrNull { it.weekday == next.dayOfWeek }?.cooked ?: 1.0
        return day.kind == PlanKind.Cook &&
            input.eaten[next] == null &&
            input.choices[next] == null &&
            (keeps ?: 1) >= TWO_DAYS &&
            cooked < RARELY_COOKED
    }

    /** Returns the day [date] as the suggestion of that day proposes it, without the dishes of [recent] days. */
    private fun suggested(input: PlanInput, date: LocalDate, recent: Set<String>): PlannedDay {
        val base = input.suggestion
        val main = engine.suggest(
            base.copy(
                date = date,
                leftovers = emptyList(),
                week = base.week.copy(recentDishes = recent),
                rhythm = input.rhythm.firstOrNull { it.weekday == date.dayOfWeek },
            ),
        )?.main
        return when (main?.kind) {
            SuggestionKind.Buy -> day(date = date, kind = PlanKind.Buy, dishId = main.dishId).copy(buy = main.buy)
            SuggestionKind.Cook, SuggestionKind.Leftover ->
                day(date = date, kind = PlanKind.Cook, dishId = main.dishId).copy(minutes = main.minutes)
            null -> day(date = date, kind = PlanKind.SomeoneCooks, dishId = null)
        }
    }

    /** Returns the day [date] of [kind] for the dish [dishId], for one day, [chosen] by the user or not. */
    private fun day(date: LocalDate, kind: PlanKind, dishId: String?, chosen: Boolean = false) = PlannedDay(
        date = date,
        kind = kind,
        dishId = dishId,
        days = 1,
        minutes = null,
        buy = null,
        chosen = chosen,
    )
}
