package com.tiop.core.data.food

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tiop.core.data.catalogue.CatalogueImporter
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Imports the food composition table, then the base catalogue, in the background, each when the app ships a version
 * not yet imported. The catalogue comes second: its recipes link to the ingredients of the table.
 */
@HiltWorker
internal class FoodTableImportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val importer: FoodTableImporter,
    private val catalogue: CatalogueImporter,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        importer.importIfNeeded()
        catalogue.importIfNeeded()
        return Result.success()
    }
}
