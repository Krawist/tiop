package com.tiop.feature.nutrition.dish

/**
 * What the nutrition page of a dish can do.
 *
 * @property onBack Leaves the page.
 * @property onChangeGoal Opens where the goal is set.
 * @property onFewerPortions Shows the step of portions below.
 * @property onMorePortions Shows the step of portions above.
 */
internal data class DishNutritionActions(
    val onBack: () -> Unit,
    val onChangeGoal: () -> Unit,
    val onFewerPortions: () -> Unit,
    val onMorePortions: () -> Unit,
)
