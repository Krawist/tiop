package com.tiop.feature.recipes.cooking

import com.tiop.core.engine.normalize.LineScaler
import com.tiop.core.engine.normalize.StepIngredients
import javax.inject.Inject

/**
 * The rules the cooking mode shows the ingredients of a step with, together.
 *
 * @property scaler Writes a line for the people cooked for.
 * @property stepIngredients Finds the lines a step names.
 */
internal class CookingLines @Inject constructor(val scaler: LineScaler, val stepIngredients: StepIngredients)
