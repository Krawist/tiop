package com.tiop.core.data.discover

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** The weekly search for new recipes, run by [DiscoveryWorker] on Wi-Fi while the phone charges. */
object DiscoverySchedule {
    private const val WORK_NAME = "recipe_discovery_weekly"
    private const val DAYS_PER_WEEK = 7L

    /** Keeps the weekly search going; a call while it is scheduled keeps it. */
    fun schedule(context: Context) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<DiscoveryWorker>(DAYS_PER_WEEK, TimeUnit.DAYS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.UNMETERED)
                        .setRequiresCharging(true)
                        .build(),
                )
                .build(),
        )
    }
}
