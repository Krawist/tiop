package com.tiop.core.engine.model

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

/**
 * What Tiop knows about the user's body and goal, from which it computes the daily needs. Until weight, height, age and
 * sex are filled, no need is computed and every status is unknown.
 *
 * @property weightKg Body weight in kilograms; `null` until given.
 * @property heightCm Height in centimetres; `null` until given.
 * @property ageYears Age in years; `null` until given.
 * @property sex Sex the needs are computed for; `null` until given.
 * @property sportDays The days of the week the user usually does sport, which raise the energy and protein needs when
 *   nothing is read from Samsung Health; empty for none.
 * @property goal What the user wants from their meals.
 * @property sendToHealthConnect Whether Tiop is linked to Samsung Health: it sends the meals and reads the activity.
 * @property weightUpdatedAt When [weightKg] was given or measured; `null` when unknown.
 * @property weightFromHealth Whether [weightKg] was read from Samsung Health rather than typed in Tiop.
 * @property mealFrom When the main meal usually starts; `null` until the user sets it.
 * @property mealTo When the main meal usually ends; `null` until the user sets it.
 * @property sportTiming Whether the user eats before or after the sport.
 */
data class NutritionProfile(
    val weightKg: Double?,
    val heightCm: Double?,
    val ageYears: Int?,
    val sex: Sex?,
    val sportDays: Set<DayOfWeek>,
    val goal: NutritionGoal,
    val sendToHealthConnect: Boolean,
    val weightUpdatedAt: Instant? = null,
    val weightFromHealth: Boolean = false,
    val mealFrom: LocalTime? = null,
    val mealTo: LocalTime? = null,
    val sportTiming: SportTiming = SportTiming.AfterSport,
)
