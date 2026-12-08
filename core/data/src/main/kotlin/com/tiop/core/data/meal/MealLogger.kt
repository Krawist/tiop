package com.tiop.core.data.meal

import com.tiop.core.engine.meal.MealLog

/** Logs the user's meals: guesses what they eat, records it and keeps the leftovers up to date. */
interface MealLogger {
    /**
     * Returns what the user may be eating, at most [limit] dishes: the leftovers still good first, the first to spoil
     * first, then the dishes eaten most often in the last weeks.
     */
    suspend fun guesses(limit: Int): List<MealGuess>

    /** Creates a dish of the user named [name], without ingredients, and returns its identifier. */
    suspend fun createDish(name: String): String

    /**
     * Records the meal of the [entry], eaten now, and returns it. A meal of a leftover eats from it; a dish cooked for
     * more people than the household eat leaves a leftover, for as many days as the dish keeps.
     */
    suspend fun log(entry: MealEntry): MealLog
}
