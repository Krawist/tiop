package com.tiop.core.ai.gemini

import com.tiop.core.ai.AiKeyRepository
import com.tiop.core.data.discover.VideoRecipeExtractor
import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.youtube.YouTubeVideo
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

internal const val VIDEO_INSTRUCTIONS =
    "You read cooking videos for a recipe app. Say whether the video teaches one recipe. If it does, give its name " +
        "in the language of the video, the servings it makes, its total time in minutes, every ingredient line with " +
        "its quantity and unit as said or shown (such as « 500 g de viande » or « 2 tomatoes »), and the steps in " +
        "order, short. Give no ingredient or step that the video does not show. Use 0 for an unknown number."

/** Default implementation for [VideoRecipeExtractor], through [GeminiClient]. */
@Singleton
internal class VideoRecipeExtractorImpl @Inject constructor(
    private val keys: AiKeyRepository,
    private val gemini: GeminiClient,
) : VideoRecipeExtractor {
    override suspend fun canRead(): Boolean = keys.geminiKey() != null

    override suspend fun extract(video: YouTubeVideo, channelName: String): RawRecipe? = gemini
        .askAboutVideo(videoUrl = video.url, instructions = VIDEO_INSTRUCTIONS, schema = RecipeSchema)
        ?.takeIf { it["isRecipe"]?.jsonPrimitive?.booleanOrNull == true }
        ?.let { answer -> recipeOf(answer = answer, video = video, channelName = channelName) }

    private companion object {
        val RecipeSchema = buildJsonObject {
            put("type", "object")
            putJsonObject("properties") {
                putJsonObject("isRecipe") { put("type", "boolean") }
                putJsonObject("name") { put("type", "string") }
                putJsonObject("servings") { put("type", "integer") }
                putJsonObject("totalMinutes") { put("type", "integer") }
                putJsonObject("ingredients") {
                    put("type", "array")
                    putJsonObject("items") { put("type", "string") }
                }
                putJsonObject("steps") {
                    put("type", "array")
                    putJsonObject("items") { put("type", "string") }
                }
            }
            putJsonArray("required") {
                listOf("isRecipe", "name", "servings", "totalMinutes", "ingredients", "steps").forEach { add(it) }
            }
        }
    }
}

/** Reads Gemini's [answer] about the [video] of [channelName] and creates its [RawRecipe], credited to the channel. */
private fun recipeOf(answer: JsonObject, video: YouTubeVideo, channelName: String) = RawRecipe(
    source = "youtube",
    externalId = video.id,
    url = video.url,
    name = answer["name"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: video.title,
    servings = answer["servings"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 },
    totalMinutes = answer["totalMinutes"]?.jsonPrimitive?.intOrNull?.takeIf { it > 0 },
    ingredients = textsOf(answer, "ingredients").map { RawIngredient(text = it, name = null, measure = null) },
    steps = textsOf(answer, "steps"),
    area = null,
    category = null,
    tags = emptySet(),
    photoUrl = video.thumbnailUrl,
    videoUrl = video.url,
    licence = null,
    attribution = channelName,
    revision = null,
)

/** Returns the texts of the array [key] of [answer], without the blank ones. */
private fun textsOf(answer: JsonObject, key: String): List<String> =
    answer[key]?.jsonArray.orEmpty().mapNotNull { it.jsonPrimitive.contentOrNull?.trim()?.takeIf(String::isNotEmpty) }
