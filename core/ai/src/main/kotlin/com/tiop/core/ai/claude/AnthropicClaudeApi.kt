package com.tiop.core.ai.claude

import android.util.Log
import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.errors.AnthropicException
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.errors.PermissionDeniedException
import com.anthropic.errors.UnauthorizedException
import com.anthropic.models.beta.AnthropicBeta
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.MessageCreateParams
import com.tiop.core.ai.KeyCheck
import java.time.Duration
import kotlin.jvm.optionals.getOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * [ClaudeApi] through Anthropic's SDK, with the user's [key]. Answers follow a JSON schema (structured outputs), and a
 * request the model declines goes to the model the server picks for the reason (server-side fallbacks).
 */
internal class AnthropicClaudeApi(key: String) :
    ClaudeApi,
    AutoCloseable {
    private val client: AnthropicClient = AnthropicOkHttpClient.builder()
        .apiKey(key)
        .timeout(TIMEOUT)
        .maxRetries(1)
        .build()

    override suspend fun check(model: String): KeyCheck = withContext(Dispatchers.IO) {
        try {
            client.models().retrieve(model)
            KeyCheck.Accepted
        } catch (e: UnauthorizedException) {
            Log.w(TAG, "Anthropic refuses the key: ${e.statusCode()}")
            KeyCheck.Refused
        } catch (e: PermissionDeniedException) {
            Log.w(TAG, "Anthropic refuses the key: ${e.statusCode()}")
            KeyCheck.Refused
        } catch (e: AnthropicServiceException) {
            Log.w(TAG, "Anthropic answers ${e.statusCode()}")
            KeyCheck.Unreachable
        } catch (e: AnthropicException) {
            // No network, or a timeout.
            Log.w(TAG, "Anthropic cannot be reached: ${e.javaClass.simpleName}")
            KeyCheck.Unreachable
        }
    }

    override suspend fun <T : Any> ask(model: String, instructions: String, prompt: String, answerType: Class<T>): T? =
        withContext(Dispatchers.IO) {
            val params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(MAX_TOKENS)
                .system(instructions)
                .addUserMessage(prompt)
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .fallbacksDefault()
                .outputConfig(answerType)
                .build()
            try {
                val message = client.beta().messages().create(params)
                if (message.stopReason().getOrNull() == BetaStopReason.REFUSAL) {
                    Log.w(TAG, "The models declined to answer")
                    null
                } else {
                    message.content().firstNotNullOfOrNull { it.text().getOrNull()?.text() }
                }
            } catch (e: AnthropicException) {
                Log.w(TAG, "Claude cannot answer: ${e.javaClass.simpleName}")
                null
            }
        }

    override fun close() {
        client.close()
    }

    private companion object {
        const val TAG = "AnthropicClaudeApi"

        // Room for the model's thinking and an answer of a few hundred words.
        const val MAX_TOKENS = 16_000L

        // A non-streamed answer: long enough for the most capable model to think, short enough to fall back.
        val TIMEOUT: Duration = Duration.ofMinutes(2)
    }
}
