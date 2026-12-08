package com.tiop.feature.recipes.importing

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.tiop.core.data.importing.ImportOutcome
import com.tiop.core.data.importing.RecipeImporter
import com.tiop.feature.recipes.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File

/**
 * Imports a link or a photo with [RecipeImporter], telling each step as its progress, then says when the recipe is
 * ready with a notification, unless the import screen shows it.
 */
@HiltWorker
internal class ImportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val importer: RecipeImporter,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val steps = mutableListOf<String>()
        val onStep: suspend (com.tiop.core.data.importing.ImportStep) -> Unit = { step ->
            steps += step.name
            setProgress(workDataOf(ImportWork.STEPS to steps.joinToString(",")))
        }
        val link = inputData.getString(ImportWork.LINK)
        val image = inputData.getString(ImportWork.IMAGE_PATH)?.let(::File)
        val outcome = when {
            link != null -> importer.importLink(link = link, onStep = onStep)
            image != null -> importer.importPhoto(
                image = image.readBytes(),
                mediaType = inputData.getString(ImportWork.MEDIA_TYPE) ?: ImportWork.JPEG,
                onStep = onStep,
            ).also { image.delete() }
            else -> ImportOutcome.NotARecipe
        }
        (outcome as? ImportOutcome.Imported)?.takeUnless { ImportWork.screenShown }?.let {
            ImportNotifications.ready(
                context = applicationContext,
                dishId = it.dishId,
                text = applicationContext.getString(R.string.import_ready_text),
            )
        }
        return Result.success(ImportWork.outputOf(outcome = outcome, steps = steps))
    }
}
