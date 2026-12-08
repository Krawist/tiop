package com.tiop.core.data.health

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.data.nutrition.NutritionProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val BACKOFF_SECONDS = 30L

// The last instant the database stores, as milliseconds: `Instant.MAX` does not fit in them.
private val LAST_INSTANT: Instant = Instant.ofEpochMilli(Long.MAX_VALUE)

/** Default implementation for [MealSender], on WorkManager and [MealSendWorker]. */
@Singleton
internal class MealSenderImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profiles: NutritionProfileRepository,
    meals: MealRepository,
) : MealSender {
    override val lastSentAt: Flow<Instant?> =
        meals.mealsBetween(from = Instant.EPOCH, to = LAST_INSTANT).map { all ->
            all.mapNotNull { it.healthSentAt }.maxOrNull()
        }

    override suspend fun send(mealId: String) {
        enqueue(name = "send-meal-$mealId", data = workDataOf(MealSendWorker.MEAL_ID to mealId))
    }

    override suspend fun delete(clientRecordId: String) {
        enqueue(name = "delete-meal-$clientRecordId", data = workDataOf(MealSendWorker.DELETE_ID to clientRecordId))
    }

    /** Asks WorkManager to run the [data] of a send, unless the user turned sending off. */
    private suspend fun enqueue(name: String, data: Data) {
        if (profiles.profile.first().sendToHealthConnect) {
            val request = OneTimeWorkRequestBuilder<MealSendWorker>()
                .setInputData(data)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
                .build()
            // The latest change of a meal replaces a send still waiting: it carries the latest figures.
            WorkManager.getInstance(context).enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
