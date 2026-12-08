package com.tiop.feature.today.reminder

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.feature.today.R
import com.tiop.feature.today.reasonSentenceOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Clock
import java.time.LocalDate

/** Suggests the dish of the day before the meal when nothing is eaten or planned yet, then schedules tomorrow's. */
@HiltWorker
internal class MealWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val planner: MealPlanner,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        planner.suggestion(LocalDate.now(clock))?.let { meal ->
            ReminderNotifications.showMeal(
                context = applicationContext,
                title = applicationContext.getString(R.string.meal_notification_title, meal.name),
                text = applicationContext.getString(reasonSentenceOf(meal.reason, daysSinceGreen = null)),
                ok = when (meal.kind) {
                    SuggestionKind.Cook -> ReminderTarget.Recipe(meal.dishId)
                    SuggestionKind.Leftover -> ReminderTarget.LogMeal
                    // « J'y vais » is on the card of « Aujourd'hui », with the place.
                    SuggestionKind.Buy -> ReminderTarget.Today
                },
            )
        }
        scheduler.scheduleNext(Reminder.Meal)
        return Result.success()
    }
}
