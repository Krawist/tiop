package com.tiop.feature.nutrition.dish

import com.tiop.core.engine.model.Nutrient

/**
 * What the nutrition page of a dish can do.
 *
 * @property onBack Leaves the page.
 * @property onChangeGoal Opens where the goal is set.
 * @property onFewerPortions Shows the step of portions below.
 * @property onMorePortions Shows the step of portions above.
 * @property onOpenNutrient Opens the sheet of a nutrient, or closes it with `null`.
 */
internal data class DishNutritionActions(
    val onBack: () -> Unit,
    val onChangeGoal: () -> Unit,
    val onFewerPortions: () -> Unit,
    val onMorePortions: () -> Unit,
    val onOpenNutrient: (Nutrient?) -> Unit,
)
