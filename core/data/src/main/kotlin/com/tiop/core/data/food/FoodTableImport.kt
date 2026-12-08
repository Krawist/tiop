package com.tiop.core.data.food

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/** The import of the food composition table and the base catalogue, run by [FoodTableImportWorker]. */
object FoodTableImport {
    private const val WORK_NAME = "food_table_import"

    /** Starts the import, which does nothing when both are up to date; a call while one runs keeps it. */
    fun schedule(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<FoodTableImportWorker>().build(),
        )
    }
}
