package com.tiop.core.data.food

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Imports the food composition table in the background, when the app ships a version not yet imported. */
@HiltWorker
internal class FoodTableImportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val importer: FoodTableImporter,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        importer.importIfNeeded()
        return Result.success()
    }
}
