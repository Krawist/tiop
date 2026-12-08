package com.tiop.feature.today.reminder

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Clock
import java.time.LocalDate

/** Asks « Il y a quelque chose à manger aujourd'hui ? » when it is worth asking, then schedules tomorrow's. */
@HiltWorker
internal class MorningWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val planner: MorningPlanner,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (planner.shouldAsk(LocalDate.now(clock))) ReminderNotifications.showMorning(applicationContext)
        scheduler.scheduleNext(Reminder.Morning)
        return Result.success()
    }
}
