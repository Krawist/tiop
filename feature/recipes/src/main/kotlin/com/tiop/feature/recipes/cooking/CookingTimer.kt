package com.tiop.feature.recipes.cooking

import java.time.Instant

/**
 * The timer of the step shown.
 *
 * @property totalSeconds The duration the step names.
 * @property endAt When it rings while it runs; `null` while it waits or is paused.
 * @property pausedSeconds The seconds left while it waits or is paused.
 */
internal data class CookingTimer(val totalSeconds: Int, val endAt: Instant?, val pausedSeconds: Int)
