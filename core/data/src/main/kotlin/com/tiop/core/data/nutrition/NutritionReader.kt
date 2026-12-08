package com.tiop.core.data.nutrition

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** The nutrition of a dish or of a day, against the user's needs. */
interface NutritionReader {
    /**
     * The [DishReport] of the dish [dishId] at [userPortions] usual portions of the user on [date]; `null` when the
     * dish is no longer there. Again after each change of the profile.
     */
    fun dish(dishId: String, userPortions: Double, date: LocalDate): Flow<DishReport?>

    /** The [DayReport] of the meals logged on [date], again after each change. */
    fun day(date: LocalDate): Flow<DayReport>
}
