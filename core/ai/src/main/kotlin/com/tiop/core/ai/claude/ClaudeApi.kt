package com.tiop.core.ai.claude

import com.tiop.core.ai.ClaudeImage
import com.tiop.core.ai.KeyCheck

/** The Messages API of Anthropic, opened by one key. */
internal interface ClaudeApi {
    /** Checks that the key opens the [model]. */
    suspend fun check(model: String): KeyCheck

    /**
     * Asks the [model] and returns its answer read as [answerType]; `null` when every model declines or Anthropic
     * cannot be reached.
     */
    suspend fun <T : Any> ask(model: String, instructions: String, prompt: String, answerType: Class<T>): T?

    /**
     * Asks the [model] about the [image] and returns its answer read as [answerType]; `null` when every model declines
     * or Anthropic cannot be reached.
     */
    suspend fun <T : Any> askAboutImage(
        model: String,
        instructions: String,
        prompt: String,
        image: ClaudeImage,
        answerType: Class<T>,
    ): T?
}
