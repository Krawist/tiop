package com.tiop.core.data.activity

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** The reading of Samsung Health, run by [ActivitySyncWorker]: once now, then once a day. */
object ActivitySyncSchedule {
    private const val DAILY_WORK = "activity_sync_daily"
    private const val NOW_WORK = "activity_sync_now"

    /** Reads Samsung Health now, when the app opens or the link is turned on, and keeps the daily reading going. */
    fun schedule(context: Context) {
        val work = WorkManager.getInstance(context)
        work.enqueueUniquePeriodicWork(
            DAILY_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<ActivitySyncWorker>(1, TimeUnit.DAYS).build(),
        )
        work.enqueueUniqueWork(
            NOW_WORK,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<ActivitySyncWorker>().build(),
        )
    }
}
