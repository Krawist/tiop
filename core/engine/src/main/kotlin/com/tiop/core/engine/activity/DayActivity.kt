package com.tiop.core.engine.activity

import java.time.Instant
import java.time.LocalDate

/**
 * What Samsung Health knows of the user's effort on one day, read through Health Connect.
 *
 * @property date The day.
 * @property activeCalories The calories burned by moving, beyond rest, in kilocalories; `null` when not read.
 * @property sessionEnds When each exercise session of the day ended; empty for none, `null` when not read.
 * @property steps The steps walked; `null` when not read.
 */
data class DayActivity(
    val date: LocalDate,
    val activeCalories: Double?,
    val sessionEnds: List<Instant>?,
    val steps: Long?,
)
