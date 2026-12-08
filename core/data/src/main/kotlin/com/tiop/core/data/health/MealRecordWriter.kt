package com.tiop.core.data.health

import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.model.Nutrient

/** Writes the meals to Health Connect, which Samsung Health reads. */
interface MealRecordWriter {
    /**
     * Writes the [meal] with the [name] of its dish and the [amounts] its portions bring, replacing what was sent of
     * it before. Throws when Health Connect refuses or cannot be reached.
     */
    suspend fun write(meal: MealLog, name: String, amounts: Map<Nutrient, Double?>)

    /** Deletes the meal sent under [clientRecordId]. Throws when Health Connect refuses or cannot be reached. */
    suspend fun delete(clientRecordId: String)
}
