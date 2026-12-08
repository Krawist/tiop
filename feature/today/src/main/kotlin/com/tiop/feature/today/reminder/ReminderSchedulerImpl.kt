package com.tiop.feature.today.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.tiop.core.data.preferences.ReminderSettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Default implementation for [ReminderScheduler], on WorkManager. */
@Singleton
internal class ReminderSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: ReminderSettingsRepository,
    private val meals: MealPlanner,
    private val clock: Clock,
) : ReminderScheduler {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun start() {
        scope.launch {
            combine(settings.morningTime, settings.mealTime) { morning, meal -> morning to meal }
                .collectLatest { (morning, meal) ->
                    enqueue(Reminder.Morning, at = morning, policy = ExistingWorkPolicy.REPLACE)
                    enqueue(Reminder.Meal, at = mealTime(meal), policy = ExistingWorkPolicy.REPLACE)
                }
        }
    }

    override suspend fun scheduleNext(reminder: Reminder) {
        val time = when (reminder) {
            Reminder.Morning -> settings.morningTime.first()
            Reminder.Meal -> mealTime(settings.mealTime.first())
        }
        enqueue(reminder, at = time, policy = ExistingWorkPolicy.APPEND_OR_REPLACE)
    }

    /** Returns the time of the suggestion: the one [set] by the user, or the one learned. */
    private suspend fun mealTime(set: LocalTime?): LocalTime =
        meals.reminderTime(set = set, today = LocalDate.now(clock))

    /** Asks WorkManager to run the [reminder] at the next [at] time, with the [policy] toward the one already there. */
    private fun enqueue(reminder: Reminder, at: LocalTime, policy: ExistingWorkPolicy) {
        val request: OneTimeWorkRequest = when (reminder) {
            Reminder.Morning -> OneTimeWorkRequestBuilder<MorningWorker>()
            Reminder.Meal -> OneTimeWorkRequestBuilder<MealWorker>()
        }.setInitialDelay(delayUntil(at).toMillis(), TimeUnit.MILLISECONDS).build()
        WorkManager.getInstance(context).enqueueUniqueWork("reminder_${reminder.name}", policy, request)
    }

    /** Returns how long until the next [time]: later today, or tomorrow when it is past. */
    private fun delayUntil(time: LocalTime): Duration {
        val now = ZonedDateTime.now(clock)
        val today = now.with(time)
        return Duration.between(now, if (today.isAfter(now)) today else today.plusDays(1))
    }
}
