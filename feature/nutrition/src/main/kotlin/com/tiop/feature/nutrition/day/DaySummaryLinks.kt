package com.tiop.feature.nutrition.day

/**
 * What « Ton bilan du jour » opens.
 *
 * @property onBack Leaves the page.
 * @property onChangeGoal Opens where the goal is set.
 * @property onOpenDish Opens the nutrition of a dish at the portions of a meal eaten.
 */
internal data class DaySummaryLinks(
    val onBack: () -> Unit,
    val onChangeGoal: () -> Unit,
    val onOpenDish: (dishId: String, portions: Double) -> Unit,
)
