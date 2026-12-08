package com.tiop.core.ai.gemini

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/"
private const val GENERATE = "generateContent"

// Watching a video takes time: a minute or more for a long recipe.
private const val READ_TIMEOUT_MILLIS = 180_000
private const val CONNECT_TIMEOUT_MILLIS = 15_000
private const val HTTP_OK = 200

/** Default implementation for [GeminiApi], with the key in a header, never in the address. */
@Singleton
internal class GeminiApiImpl @Inject constructor() : GeminiApi {
    override suspend fun models(key: String): List<String> {
        val answer = Json.parseToJsonElement(call(key = key, path = "models?pageSize=1000", body = null)).jsonObject
        return answer["models"]?.jsonArray.orEmpty()
            .map { it.jsonObject }
            .filter { model ->
                model["supportedGenerationMethods"]?.jsonArray.orEmpty().any { it.jsonPrimitive.content == GENERATE }
            }
            .mapNotNull { it["name"]?.jsonPrimitive?.contentOrNull }
    }

    override suspend fun generate(key: String, model: String, request: JsonObject): String? {
        val answer = Json.parseToJsonElement(call(key = key, path = "$model:$GENERATE", body = request.toString()))
        return answer.jsonObject["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.contentOrNull
    }

    /** Calls the [path] of the API with the [key], posting the [body] when there is one; returns the answer. */
    private suspend fun call(key: String, path: String, body: String?): String = withContext(Dispatchers.IO) {
        val connection = URL(BASE_URL + path).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = CONNECT_TIMEOUT_MILLIS
            connection.readTimeout = READ_TIMEOUT_MILLIS
            connection.setRequestProperty("x-goog-api-key", key)
            body?.let { json ->
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(json.toByteArray()) }
            }
            val code = connection.responseCode
            if (code != HTTP_OK) throw IOException("Gemini answers $code")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
