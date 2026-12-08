package com.tiop.feature.settings.health

import com.tiop.core.engine.model.SportTiming
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * The user's habits, in « Santé et nutrition ».
 *
 * @property mealFrom When the main meal starts; `null` until the user sets it.
 * @property mealTo When the main meal ends; `null` until the user sets it.
 * @property sportTiming Whether the user eats before or after the sport.
 * @property seenSportDays The days of the sessions of the last four weeks, when they differ from the usual sport
 *   days; `null` otherwise.
 */
internal data class HabitsUiState(
    val mealFrom: LocalTime?,
    val mealTo: LocalTime?,
    val sportTiming: SportTiming,
    val seenSportDays: Set<DayOfWeek>?,
)
