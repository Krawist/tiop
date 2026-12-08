package com.tiop.feature.today.reminder

import java.time.LocalDate
import java.time.LocalTime

/** Decides when and what Tiop suggests before the meal. */
internal interface MealPlanner {
    /**
     * Returns the [MealReminder] of [today]; `null` when a main meal is already logged, when the morning answer says
     * someone cooks or the meal is bought, or when no dish fits.
     */
    suspend fun suggestion(today: LocalDate): MealReminder?

    /** Returns the time of the suggestion: the one the user [set], or the one learned from the meals logged. */
    suspend fun reminderTime(set: LocalTime?, today: LocalDate): LocalTime
}
