package com.tiop.core.data.health

import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** Sends the logged meals to Samsung Health, through Health Connect, when the user turned it on. */
interface MealSender {
    /** When a meal was last sent; `null` before the first. Again after each send. */
    val lastSentAt: Flow<Instant?>

    /** Sends the meal [mealId] in the background, again until it goes through, when sending is on. */
    suspend fun send(mealId: String)

    /** Deletes the meal sent under [clientRecordId] in the background, when sending is on. */
    suspend fun delete(clientRecordId: String)
}
