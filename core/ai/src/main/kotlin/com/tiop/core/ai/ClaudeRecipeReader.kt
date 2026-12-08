package com.tiop.core.ai

import com.tiop.core.data.importing.RecipeReader
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.sources.importing.WebPage
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

internal const val READ_INSTRUCTIONS =
    "You read recipes for a recipe app. Say whether the content holds one recipe. If it does, give its name, the " +
        "servings, the total time in minutes, every ingredient line with its quantity and unit as written (such as " +
        "« 500 g de viande »), and the steps in order, short. Give nothing that the content does not say. Use 0 for " +
        "an unknown number."

/** Default implementation for [RecipeReader], through [ClaudeClient]. */
@Singleton
internal class ClaudeRecipeReader @Inject constructor(
    private val keys: AiKeyRepository,
    private val claude: ClaudeClient,
) : RecipeReader {
    override suspend fun canRead(): Boolean = keys.claudeKey() != null

    override suspend fun fromPage(page: WebPage): RawRecipe? {
        val host = URI(page.url).host.orEmpty().removePrefix("www.")
        return claude.ask(
            instructions = READ_INSTRUCTIONS,
            prompt = "Page: ${page.title}\n\n${page.text}",
            answerType = RecipeAnswer::class.java,
        )?.takeIf { it.isRecipe }?.let { answer ->
            rawOf(
                answer = answer,
                source = host,
                externalId = URI(page.url).path.orEmpty().trim('/').ifEmpty { host },
                url = page.url,
                attribution = host,
            )
        }
    }

    override suspend fun fromPhoto(image: ByteArray, mediaType: String, externalId: String): RawRecipe? = claude
        .askAboutImage(
            instructions = READ_INSTRUCTIONS,
            prompt = "This is a photo of a printed recipe.",
            image = ClaudeImage(bytes = image, mediaType = mediaType),
            answerType = RecipeAnswer::class.java,
        )
        ?.takeIf { it.isRecipe }
        ?.let { rawOf(answer = it, source = PHOTO, externalId = externalId, url = "", attribution = PHOTO_CREDIT) }

    private companion object {
        const val PHOTO = "photo"
        const val PHOTO_CREDIT = "Photo"
    }
}

/** Reads Claude's [answer] and creates the [RawRecipe] of the [source], as [externalId], at [url]. */
private fun rawOf(answer: RecipeAnswer, source: String, externalId: String, url: String, attribution: String) =
    RawRecipe(
        source = source,
        externalId = externalId,
        url = url,
        name = answer.name,
        servings = answer.servings.takeIf { it > 0 },
        totalMinutes = answer.totalMinutes.takeIf { it > 0 },
        ingredients = answer.ingredients.filter { it.isNotBlank() }
            .map { RawIngredient(text = it.trim(), name = null, measure = null) },
        steps = answer.steps.map { it.trim() }.filter { it.isNotEmpty() },
        area = null,
        category = null,
        tags = emptySet(),
        photoUrl = null,
        videoUrl = null,
        licence = null,
        attribution = attribution,
        revision = null,
    )
