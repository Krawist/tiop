package com.tiop.feature.recipes.cooking

import java.time.Instant

/** A [CookingTimerAlarm] that remembers what it was asked. */
internal class FakeCookingTimerAlarm : CookingTimerAlarm {
    /** When the alarm rings; `null` when none is set. */
    var scheduledAt: Instant? = null

    /** When the countdown notification ends; `null` when none shows. */
    var countdownTo: Instant? = null

    override fun schedule(endAt: Instant, dishName: String) {
        scheduledAt = endAt
    }

    override fun cancel() {
        scheduledAt = null
        countdownTo = null
    }

    override fun showCountdown(endAt: Instant, dishName: String) {
        countdownTo = endAt
    }

    override fun hideCountdown() {
        countdownTo = null
    }
}
