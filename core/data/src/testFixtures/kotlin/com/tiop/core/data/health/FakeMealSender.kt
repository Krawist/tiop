package com.tiop.core.data.health

import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow

/** A [MealSender] that remembers what it was asked to send and delete, for the tests of other modules. */
class FakeMealSender : MealSender {
    override val lastSentAt = MutableStateFlow<Instant?>(null)

    /** The meals given to [send], in order. */
    val sent = mutableListOf<String>()

    /** The records given to [delete], in order. */
    val deleted = mutableListOf<String>()

    override suspend fun send(mealId: String) {
        sent += mealId
    }

    override suspend fun delete(clientRecordId: String) {
        deleted += clientRecordId
    }
}
