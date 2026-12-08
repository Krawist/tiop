package com.tiop.core.data.activity

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** Reads the activity and the weight from Samsung Health. A failure keeps what was read before, silently. */
@HiltWorker
internal class ActivitySyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sync: ActivitySync,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        try {
            sync.sync()
        } catch (
            @Suppress("TooGenericExceptionCaught") e: Exception,
        ) {
            // Health Connect missing, busy or refused: the values read before stay, and no screen shows an error.
            Log.w(TAG, "Health Connect could not be read", e)
        }
        return Result.success()
    }

    private companion object {
        const val TAG = "ActivitySyncWorker"
    }
}
