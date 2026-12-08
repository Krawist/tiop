package com.tiop.core.data.nutrition

import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.PortionNutrition

/**
 * The nutrition of a dish at some portions of the user.
 *
 * @property name The dish.
 * @property goal The goal the figures are compared against.
 * @property sportDay Whether today is a sport day, which raises the needs.
 * @property nutrition What the portions bring.
 * @property known Whether its nutrition is known: every line matched with its grams.
 */
data class DishReport(
    val name: String,
    val goal: NutritionGoal,
    val sportDay: Boolean,
    val nutrition: PortionNutrition,
    val known: Boolean,
)
