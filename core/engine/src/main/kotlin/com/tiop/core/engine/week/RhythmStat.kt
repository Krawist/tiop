package com.tiop.core.engine.week

import java.time.DayOfWeek

/**
 * How the user usually eats on one day of the week, from the last weeks.
 *
 * @property weekday The day of the week.
 * @property cooked Share of these days with a meal cooked at home, from 0 to 1.
 * @property leftovers Share of these days eating leftovers, and nothing cooked.
 * @property bought Share of these days eating a bought meal only.
 * @property out Share of these days without a meal logged: eaten out, or not logged.
 * @property days How many of these days the shares come from.
 */
data class RhythmStat(
    val weekday: DayOfWeek,
    val cooked: Double,
    val leftovers: Double,
    val bought: Double,
    val out: Double,
    val days: Int,
)
