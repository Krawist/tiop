package com.tiop.feature.recipes.cooking

import java.time.Instant

/** The cooking timer outside the screen: the alarm at its end and the notification that counts down. */
internal interface CookingTimerAlarm {
    /** Rings a notification for the dish [dishName] at [endAt], even when the app is closed. */
    fun schedule(endAt: Instant, dishName: String)

    /** Cancels the alarm and the notification that counts down. */
    fun cancel()

    /** Shows a notification that counts down to [endAt], while the user is out of the cooking mode. */
    fun showCountdown(endAt: Instant, dishName: String)

    /** Hides the notification that counts down, once the user is back in the cooking mode. */
    fun hideCountdown()
}
