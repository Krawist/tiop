package com.tiop.core.data.meal

import com.tiop.core.engine.meal.MealLog
import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** The meals the user ate. */
interface MealRepository {
    /** The meals eaten from [from] included to [to] excluded, by time, again after each change. */
    fun mealsBetween(from: Instant, to: Instant): Flow<List<MealLog>>

    /** Returns the meal [id], or `null` when there is none. */
    suspend fun getMeal(id: String): MealLog?

    /** The meals bought at the place [placeId], by time, again after each change. */
    fun mealsAt(placeId: String): Flow<List<MealLog>>

    /** Saves the [meal], replacing the one of the same ID. */
    suspend fun save(meal: MealLog)

    /** Deletes the meal [id]. */
    suspend fun delete(id: String)
}
