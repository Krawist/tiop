package com.tiop.feature.history

import com.tiop.core.engine.week.WeekState
import java.time.LocalDate

/**
 * What « Historique » shows.
 *
 * @property loading Whether the meals are still being read.
 * @property period The view shown.
 * @property start The first day of the period, a Monday or the first of the month.
 * @property mealCount How many meals the period holds.
 * @property days The days of the period with meals, the latest first.
 * @property week The state of the week, which the card of the period tells.
 * @property repeatedDish The name of the dish the week's remark names, when it names one; `null` otherwise.
 * @property editing The meal whose sheet is open, to change its portion or delete it; `null` when none is.
 */
internal data class HistoryUiState(
    val loading: Boolean,
    val period: HistoryPeriod,
    val start: LocalDate,
    val mealCount: Int,
    val days: List<MealDay>,
    val week: WeekState?,
    val repeatedDish: String?,
    val editing: MealRow?,
)
