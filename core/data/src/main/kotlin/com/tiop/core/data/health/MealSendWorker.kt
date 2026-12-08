package com.tiop.core.data.health

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.data.nutrition.NutritionReader
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Clock
import kotlinx.coroutines.flow.first

// After five tries, a send gives up: the meal stays not sent, and the next change of it tries again.
private const val MAX_ATTEMPTS = 5

/**
 * Sends one meal to Health Connect, or deletes one, and keeps the time of the send on the meal. A failure is tried
 * again later; a permission taken back is not.
 */
@HiltWorker
internal class MealSendWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val meals: MealRepository,
    private val nutrition: NutritionReader,
    private val writer: MealRecordWriter,
    private val clock: Clock,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        inputData.getString(DELETE_ID)?.let { writer.delete(it) }
        inputData.getString(MEAL_ID)?.let { sendMeal(it) }
        Result.success()
    } catch (e: SecurityException) {
        // Health Connect refuses: the user took the permission back. Trying again would not help.
        Log.w(TAG, "Health Connect refused the meal", e)
        Result.failure()
    } catch (
        @Suppress("TooGenericExceptionCaught") e: Exception,
    ) {
        // Health Connect is busy or not reachable: tried again later, a few times.
        Log.w(TAG, "Health Connect could not take the meal, try ${runAttemptCount + 1}", e)
        if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
    }

    /** Sends the meal [mealId] with the figures of its portions, and notes when it was sent. */
    private suspend fun sendMeal(mealId: String) {
        meals.getMeal(mealId)?.let { meal ->
            val day = meal.eatenAt.atZone(clock.zone).toLocalDate()
            nutrition.dish(dishId = meal.dishId, userPortions = meal.portions, date = day).first()?.let { report ->
                writer.write(meal = meal, name = report.name, amounts = report.nutrition.amounts)
                meals.save(meal.copy(healthSentAt = clock.instant()))
            }
        }
    }

    companion object {
        private const val TAG = "MealSendWorker"

        /** The meal to send. */
        const val MEAL_ID = "mealId"

        /** The client record identifier of the meal to delete. */
        const val DELETE_ID = "deleteId"
    }
}
