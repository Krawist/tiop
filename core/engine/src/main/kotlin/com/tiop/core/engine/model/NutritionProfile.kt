package com.tiop.core.engine.model

import java.time.DayOfWeek

/**
 * What Tiop knows about the user's body and goal, from which it computes the daily needs. Until weight, height, age and
 * sex are filled, no need is computed and every status is unknown.
 *
 * @property weightKg Body weight in kilograms; `null` until given.
 * @property heightCm Height in centimetres; `null` until given.
 * @property ageYears Age in years; `null` until given.
 * @property sex Sex the needs are computed for; `null` until given.
 * @property sportDays Days of the week the user does sport, which raise the energy and protein needs; empty for none.
 * @property goal What the user wants from their meals.
 * @property sendToHealthConnect Whether each logged meal is sent to Health Connect.
 */
data class NutritionProfile(
    val weightKg: Double?,
    val heightCm: Double?,
    val ageYears: Int?,
    val sex: Sex?,
    val sportDays: Set<DayOfWeek>,
    val goal: NutritionGoal,
    val sendToHealthConnect: Boolean,
)
