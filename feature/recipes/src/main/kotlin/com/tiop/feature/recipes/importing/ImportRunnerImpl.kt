package com.tiop.feature.recipes.importing

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Default implementation for [ImportRunner], through WorkManager. */
@Singleton
internal class ImportRunnerImpl @Inject constructor(@param:ApplicationContext private val context: Context) :
    ImportRunner {
    private val work = WorkManager.getInstance(context)

    override suspend fun start(request: ImportRequest): String? {
        val input = request.link?.let { workDataOf(ImportWork.LINK to it) } ?: request.imageUri?.let { uri ->
            // The app that shared the photo lets Tiop read it only for a while: it is copied before the work starts.
            copyOf(Uri.parse(uri))?.let { file ->
                workDataOf(
                    ImportWork.IMAGE_PATH to file.path,
                    ImportWork.MEDIA_TYPE to (context.contentResolver.getType(Uri.parse(uri)) ?: ImportWork.JPEG),
                )
            }
        }
        return input?.let {
            val job = OneTimeWorkRequestBuilder<ImportWorker>().setInputData(it).build()
            work.enqueueUniqueWork(ImportWork.NAME, ExistingWorkPolicy.REPLACE, job)
            job.id.toString()
        }
    }

    override fun progressOf(id: String): Flow<ImportProgress?> = work.getWorkInfoByIdFlow(UUID.fromString(id)).map {
        it?.let { info ->
            val finished = info.state == WorkInfo.State.SUCCEEDED
            ImportProgress(
                reached = ImportWork.stepsOf(if (finished) info.outputData else info.progress),
                outcome = if (finished) ImportWork.outcomeOf(info.outputData) else null,
            )
        }
    }

    /** Copies the image at [uri] into the cache of the app and returns the copy; `null` when it cannot be read. */
    private suspend fun copyOf(uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                File(context.cacheDir, "import-${UUID.randomUUID()}").also { file ->
                    file.outputStream().use { input.copyTo(it) }
                }
            }
        } catch (e: SecurityException) {
            // The app that shared the photo no longer lets Tiop read it.
            Log.w(TAG, "The photo cannot be read", e)
            null
        } catch (e: IOException) {
            Log.w(TAG, "The photo cannot be read", e)
            null
        }
    }

    private companion object {
        const val TAG = "ImportRunner"
    }
}
