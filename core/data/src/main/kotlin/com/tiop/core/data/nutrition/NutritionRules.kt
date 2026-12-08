package com.tiop.core.data.nutrition

import com.tiop.core.engine.nutrition.DishNutrition
import com.tiop.core.engine.nutrition.PortionNutritionRules
import javax.inject.Inject

/**
 * The rules a nutrition report is made with, together.
 *
 * @property dish Adds up the nutrients of the lines of a dish, and of the meals of a day.
 * @property portion Measures them against the zones of the day.
 * @property portions Sizes the user's portion.
 */
internal class NutritionRules @Inject constructor(
    val dish: DishNutrition,
    val portion: PortionNutritionRules,
    val portions: MealPortions,
)
