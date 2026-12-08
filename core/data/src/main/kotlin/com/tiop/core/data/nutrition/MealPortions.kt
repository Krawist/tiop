package com.tiop.core.data.nutrition

import java.time.LocalDate

/** The size of the user's usual portion, in standard portions of a dish. */
interface MealPortions {
    /**
     * Returns how many standard portions of a dish [userPortions] usual portions of the user are on [date]: bigger
     * with fewer meals a day, and on a sport day.
     */
    suspend fun standardPortions(userPortions: Double, date: LocalDate): Double
}
