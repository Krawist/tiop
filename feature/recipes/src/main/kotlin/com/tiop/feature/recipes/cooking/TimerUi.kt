package com.tiop.feature.recipes.cooking

/**
 * The timer as the cooking mode shows it.
 *
 * @property totalSeconds The duration of the step.
 * @property remainingSeconds The seconds left.
 * @property running Whether it counts down.
 * @property started Whether it was started once for this step.
 */
internal data class TimerUi(
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val running: Boolean,
    val started: Boolean,
)
