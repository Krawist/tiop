package com.tiop.core.data.importing

import android.util.Log
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.discover.RecipeDiscovery
import com.tiop.core.data.discover.VideoRecipeExtractor
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.source.RawRecipe
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "RecipeImporter"

/** Default implementation for [RecipeImporter]. */
@Singleton
internal class RecipeImporterImpl @Inject constructor(
    private val readers: ImportReaders,
    private val video: VideoRecipeExtractor,
    private val claude: RecipeReader,
    private val discovery: RecipeDiscovery,
    private val dishes: DishRepository,
) : RecipeImporter {
    override suspend fun importLink(link: String, onStep: suspend (ImportStep) -> Unit): ImportOutcome = try {
        if (readers.feed.isVideoLink(link)) importVideo(link, onStep) else importPage(link, onStep)
    } catch (e: IOException) {
        Log.w(TAG, "$link cannot be read", e)
        ImportOutcome.Unreachable
    }

    override suspend fun importPhoto(
        image: ByteArray,
        mediaType: String,
        onStep: suspend (ImportStep) -> Unit,
    ): ImportOutcome = if (claude.canRead()) {
        onStep(ImportStep.Found)
        val id = "photo-${UUID.randomUUID()}"
        claude.fromPhoto(image = image, mediaType = mediaType, externalId = id)
            ?.let { keep(it, onStep) } ?: ImportOutcome.NotARecipe
    } else {
        ImportOutcome.NeedsKey(AiProvider.Claude)
    }

    /** Imports the YouTube video at [link], read by Gemini. */
    private suspend fun importVideo(link: String, onStep: suspend (ImportStep) -> Unit): ImportOutcome =
        if (video.canRead()) {
            readers.feed.shared(link)?.let { shared ->
                onStep(ImportStep.Found)
                video.extract(video = shared.video, channelName = shared.channelName)?.let { keep(it, onStep) }
                    ?: ImportOutcome.NotARecipe
            } ?: ImportOutcome.NotARecipe
        } else {
            ImportOutcome.NeedsKey(AiProvider.Gemini)
        }

    /** Imports the web page at [link], from its schema.org data, or read by Claude when it has none. */
    private suspend fun importPage(link: String, onStep: suspend (ImportStep) -> Unit): ImportOutcome {
        val page = readers.pages.pageOf(url = link, html = readers.http.get(link))
        onStep(ImportStep.Found)
        val structured = readers.pages.recipeOf(page)
        return when {
            structured != null -> keep(structured, onStep)
            claude.canRead() -> claude.fromPage(page)?.let { keep(it, onStep) } ?: ImportOutcome.NotARecipe
            else -> ImportOutcome.NeedsKey(AiProvider.Claude)
        }
    }

    /**
     * Normalizes the [recipe] and keeps it as a recipe of the user: in « Recettes » at once, and never changed by an
     * update of the catalogue.
     */
    private suspend fun keep(recipe: RawRecipe, onStep: suspend (ImportStep) -> Unit): ImportOutcome {
        onStep(ImportStep.Recipe)
        val dishId = discovery.setAside(recipe)
        onStep(ImportStep.Lines)
        dishes.getRecipe(dishId)?.let { saved ->
            dishes.saveRecipe(
                saved.copy(dish = saved.dish.copy(tags = saved.dish.tags - DishTags.DISCOVERED, userEdited = true)),
            )
        }
        onStep(ImportStep.Saved)
        return ImportOutcome.Imported(dishId)
    }
}
