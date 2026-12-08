package com.tiop.feature.today.reminder

/** Keeps the morning question and the suggestion before the meal scheduled at their times. */
interface ReminderScheduler {
    /** Schedules both reminders, then again after each change of their times, for as long as the app runs. */
    fun start()

    /**
     * Schedules the next [reminder] after the one that just ran, at its time tomorrow or later today. It waits for the
     * running one to end instead of cancelling it.
     */
    suspend fun scheduleNext(reminder: Reminder)
}
