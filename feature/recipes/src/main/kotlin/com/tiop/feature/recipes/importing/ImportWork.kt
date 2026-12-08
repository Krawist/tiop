package com.tiop.feature.recipes.importing

import androidx.work.Data
import androidx.work.workDataOf
import com.tiop.core.data.importing.AiProvider
import com.tiop.core.data.importing.ImportOutcome
import com.tiop.core.data.importing.ImportStep

/** What [ImportWorker] takes and gives, and whether the import screen shows its progress. */
internal object ImportWork {
    const val NAME = "recipe_import"
    const val LINK = "link"
    const val IMAGE_PATH = "imagePath"
    const val MEDIA_TYPE = "mediaType"
    const val STEPS = "steps"
    const val JPEG = "image/jpeg"
    private const val OUTCOME = "outcome"
    private const val DISH_ID = "dishId"
    private const val PROVIDER = "provider"
    private const val IMPORTED = "imported"
    private const val NOT_A_RECIPE = "notARecipe"
    private const val NEEDS_KEY = "needsKey"
    private const val UNREACHABLE = "unreachable"

    /** Whether the import screen is open: the recipe then opens there, with no notification. */
    @Volatile
    var screenShown = false

    /** Returns the output of an import that ended with [outcome] after the [steps]. */
    fun outputOf(outcome: ImportOutcome, steps: List<String>): Data = workDataOf(
        STEPS to steps.joinToString(","),
        OUTCOME to when (outcome) {
            is ImportOutcome.Imported -> IMPORTED
            ImportOutcome.NotARecipe -> NOT_A_RECIPE
            is ImportOutcome.NeedsKey -> NEEDS_KEY
            ImportOutcome.Unreachable -> UNREACHABLE
        },
        DISH_ID to (outcome as? ImportOutcome.Imported)?.dishId,
        PROVIDER to (outcome as? ImportOutcome.NeedsKey)?.provider?.name,
    )

    /** Reads the [data] of an import, its progress or its output, and returns the steps it reached. */
    fun stepsOf(data: Data): List<ImportStep> = data.getString(STEPS).orEmpty().split(',')
        .mapNotNull { name -> ImportStep.entries.firstOrNull { it.name == name } }

    /** Reads the [output] of an import and returns how it ended; `null` when it has no outcome. */
    fun outcomeOf(output: Data): ImportOutcome? = when (output.getString(OUTCOME)) {
        IMPORTED -> output.getString(DISH_ID)?.let { ImportOutcome.Imported(it) }
        NOT_A_RECIPE -> ImportOutcome.NotARecipe
        NEEDS_KEY -> AiProvider.entries.firstOrNull { it.name == output.getString(PROVIDER) }
            ?.let { ImportOutcome.NeedsKey(it) }
        UNREACHABLE -> ImportOutcome.Unreachable
        else -> null
    }
}
