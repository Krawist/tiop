package com.tiop.core.ai.gemini

import kotlinx.serialization.json.JsonObject

/** The Gemini API, over HTTP. */
internal interface GeminiApi {
    /** Returns the names of the models the [key] can use to generate content, such as « models/gemini-2.5-flash ». */
    suspend fun models(key: String): List<String>

    /**
     * Sends the [request] to the [model] with the [key] and returns the text of its first answer, or `null` when the
     * model gives none. Throws an `IOException` when Gemini cannot be reached or refuses.
     */
    suspend fun generate(key: String, model: String, request: JsonObject): String?
}
