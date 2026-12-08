package com.tiop.core.ai.gemini

import kotlinx.serialization.json.JsonObject

/** Asks Gemini about a public YouTube video, with the saved key and the newest Flash model. */
internal interface GeminiClient {
    /**
     * Sends the video at [videoUrl] with the [instructions] and returns Gemini's answer, which follows the JSON
     * [schema]. Returns `null` when no Gemini key is saved or when Gemini cannot answer.
     */
    suspend fun askAboutVideo(videoUrl: String, instructions: String, schema: JsonObject): JsonObject?
}
