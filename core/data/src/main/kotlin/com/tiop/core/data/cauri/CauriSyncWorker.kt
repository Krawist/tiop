package com.tiop.core.data.cauri

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Reads the food expenses of Cauri. Nothing happens while the link is off. */
@HiltWorker
internal class CauriSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val expenses: CauriExpenses,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        expenses.sync()
        return Result.success()
    }
}
