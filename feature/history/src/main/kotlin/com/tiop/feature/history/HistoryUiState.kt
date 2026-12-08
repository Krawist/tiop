package com.tiop.feature.history

import java.time.LocalDate

/**
 * What « Historique » shows.
 *
 * @property loading Whether the meals are still being read.
 * @property period The view shown.
 * @property start The first day of the period, a Monday or the first of the month.
 * @property mealCount How many meals the period holds.
 * @property days The days of the period with meals, the latest first.
 * @property editing The meal whose sheet is open, to change its portion or delete it; `null` when none is.
 */
internal data class HistoryUiState(
    val loading: Boolean,
    val period: HistoryPeriod,
    val start: LocalDate,
    val mealCount: Int,
    val days: List<MealDay>,
    val editing: MealRow?,
)
