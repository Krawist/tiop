package com.tiop.core.data.cauri

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** The reading of the food expenses of Cauri, run by [CauriSyncWorker]: once now, then once a day. */
object CauriSyncSchedule {
    private const val DAILY_WORK = "cauri_sync_daily"
    private const val NOW_WORK = "cauri_sync_now"

    /** Reads Cauri now, when the app opens or the link is turned on, and keeps the daily reading going. */
    fun schedule(context: Context) {
        val work = WorkManager.getInstance(context)
        work.enqueueUniquePeriodicWork(
            DAILY_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<CauriSyncWorker>(1, TimeUnit.DAYS).build(),
        )
        work.enqueueUniqueWork(
            NOW_WORK,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<CauriSyncWorker>().build(),
        )
    }
}
