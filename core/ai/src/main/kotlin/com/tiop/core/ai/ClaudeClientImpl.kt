package com.tiop.core.ai

import com.tiop.core.ai.claude.ClaudeApiFactory
import com.tiop.core.data.preferences.UserPreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Default implementation for [ClaudeClient]: the saved key and model, through [ClaudeApiFactory]. */
@Singleton
internal class ClaudeClientImpl @Inject constructor(
    private val keys: AiKeyRepository,
    private val preferences: UserPreferencesRepository,
    private val apis: ClaudeApiFactory,
) : ClaudeClient {
    override suspend fun <T : Any> ask(instructions: String, prompt: String, answerType: Class<T>): T? =
        keys.claudeKey()?.let { key ->
            apis.create(key).ask(
                model = preferences.claudeModel.first(),
                instructions = instructions,
                prompt = prompt,
                answerType = answerType,
            )
        }

    override suspend fun <T : Any> askAboutImage(
        instructions: String,
        prompt: String,
        image: ClaudeImage,
        answerType: Class<T>,
    ): T? = keys.claudeKey()?.let { key ->
        apis.create(key).askAboutImage(
            model = preferences.claudeModel.first(),
            instructions = instructions,
            prompt = prompt,
            image = image,
            answerType = answerType,
        )
    }
}
