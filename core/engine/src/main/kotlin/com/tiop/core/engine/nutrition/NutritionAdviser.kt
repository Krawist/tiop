package com.tiop.core.engine.nutrition

/** Chooses what Tiop says of a portion or of a day, from its statuses. */
interface NutritionAdviser {
    /** Reads the statuses of the [nutrition] and returns the most pressing [NutritionAdvice]. */
    fun adviceOf(nutrition: PortionNutrition): NutritionAdvice
}
