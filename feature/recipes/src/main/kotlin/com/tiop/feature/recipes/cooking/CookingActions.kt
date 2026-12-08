package com.tiop.feature.recipes.cooking

/**
 * What the user does in the cooking mode.
 *
 * @property onStartTimer Starts the timer of the step, or resumes it.
 * @property onPauseTimer Pauses it.
 * @property onPrevious Shows the step before.
 * @property onNext Shows the next step.
 * @property onFinished Ends the cooking, after the last step.
 */
internal data class CookingActions(
    val onStartTimer: () -> Unit,
    val onPauseTimer: () -> Unit,
    val onPrevious: () -> Unit,
    val onNext: () -> Unit,
    val onFinished: () -> Unit,
)
