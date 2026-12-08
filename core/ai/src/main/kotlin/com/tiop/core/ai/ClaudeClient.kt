package com.tiop.core.ai

/** Asks Claude, with the user's key and model, for an answer in a fixed shape. */
interface ClaudeClient {
    /**
     * Sends [instructions] and [prompt] to Claude and returns its answer read as [answerType], whose properties form
     * the JSON schema the answer must follow. Returns `null` when no key is saved, when every model declines, or when
     * Claude cannot be reached: the caller then does its work without a model.
     */
    suspend fun <T : Any> ask(instructions: String, prompt: String, answerType: Class<T>): T?

    /**
     * Sends [instructions], [prompt] and the [image] to Claude and returns its answer read as [answerType]. Returns
     * `null` in the same cases as [ask].
     */
    suspend fun <T : Any> askAboutImage(
        instructions: String,
        prompt: String,
        image: ClaudeImage,
        answerType: Class<T>,
    ): T?
}
