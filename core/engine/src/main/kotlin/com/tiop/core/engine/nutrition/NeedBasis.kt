package com.tiop.core.engine.nutrition

/**
 * The figures a day's needs were computed from, to explain them to the user.
 *
 * @property restingEnergy Energy the body burns at rest (Mifflin–St Jeor), in kilocalories.
 * @property sportDay Whether the day is a sport day.
 * @property activityFactor What the resting energy is multiplied by: the day's activity, or daily life alone when
 *   [activeCalories] are added.
 * @property activeCalories The calories burned by moving that day, read from Samsung Health and added to the
 *   maintenance; `null` when not read.
 * @property maintenanceEnergy Energy that keeps the weight stable, in kilocalories.
 * @property targetEnergy Energy the goal aims at, in kilocalories.
 * @property weightKg Body weight the protein need is computed for, in kilograms.
 * @property proteinPerKgMin Lowest good protein amount, in grams per kilogram of body weight.
 * @property proteinPerKgMax Highest good protein amount, in grams per kilogram of body weight.
 */
data class NeedBasis(
    val restingEnergy: Double,
    val sportDay: Boolean,
    val activityFactor: Double,
    val activeCalories: Double?,
    val maintenanceEnergy: Double,
    val targetEnergy: Double,
    val weightKg: Double,
    val proteinPerKgMin: Double,
    val proteinPerKgMax: Double,
)
