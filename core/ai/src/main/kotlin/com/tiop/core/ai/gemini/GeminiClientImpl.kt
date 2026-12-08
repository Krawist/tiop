package com.tiop.core.ai.gemini

import android.util.Log
import com.tiop.core.ai.AiKeyRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

// When the list of models cannot be read: a Flash model that reads YouTube videos.
private const val FALLBACK_MODEL = "models/gemini-2.5-flash"
private val FlashVersion = Regex("""^models/gemini-(\d+(?:\.\d+)?)-flash$""")

/**
 * Default implementation for [GeminiClient]. The model is the Flash model of the highest version the key can use, read
 * once from the API: names change too often to be written in the app.
 */
@Singleton
internal class GeminiClientImpl @Inject constructor(private val keys: AiKeyRepository, private val api: GeminiApi) :
    GeminiClient {
    private var model: String? = null

    override suspend fun askAboutVideo(videoUrl: String, instructions: String, schema: JsonObject): JsonObject? =
        keys.geminiKey()?.let { key ->
            val request = buildJsonObject {
                putJsonObject("systemInstruction") {
                    putJsonArray("parts") { addJsonObject { put("text", instructions) } }
                }
                putJsonArray("contents") {
                    addJsonObject {
                        putJsonArray("parts") {
                            addJsonObject { putJsonObject("fileData") { put("fileUri", videoUrl) } }
                            add(buildJsonObject { put("text", "Watch this video and answer.") })
                        }
                    }
                }
                putJsonObject("generationConfig") {
                    put("responseMimeType", "application/json")
                    put("responseSchema", schema)
                }
            }
            try {
                api.generate(key = key, model = modelFor(key), request = request)
                    ?.let { Json.parseToJsonElement(it).jsonObject }
            } catch (e: IOException) {
                Log.w(TAG, "Gemini cannot answer", e)
                null
            } catch (e: SerializationException) {
                Log.w(TAG, "Gemini answered no JSON", e)
                null
            }
        }

    /** Returns the model to use with [key]: the newest Flash one, read once, or [FALLBACK_MODEL]. */
    private suspend fun modelFor(key: String): String = model ?: run {
        val found = try {
            api.models(key)
                .mapNotNull { name ->
                    FlashVersion.find(name)?.groupValues?.get(1)?.split('.')?.map(String::toInt)?.let { name to it }
                }
                // « 3.10 » is newer than « 3.9 »: versions compare number by number.
                .maxWithOrNull { a, b -> compareVersions(a.second, b.second) }
                ?.first
        } catch (e: IOException) {
            Log.w(TAG, "The models of Gemini cannot be listed", e)
            null
        }
        (found ?: FALLBACK_MODEL).also { model = it }
    }

    private companion object {
        const val TAG = "GeminiClient"
    }
}

/** Compares two versions [a] and [b] number by number, a missing number counting as 0. */
private fun compareVersions(a: List<Int>, b: List<Int>): Int = (0 until maxOf(a.size, b.size))
    .map { (a.getOrNull(it) ?: 0).compareTo(b.getOrNull(it) ?: 0) }
    .firstOrNull { it != 0 } ?: 0
