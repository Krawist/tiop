package com.tiop.core.ai

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Default implementation for [AiRouter]. The on-device model comes later; until then a phone without key has none. */
@Singleton
internal class AiRouterImpl @Inject constructor(private val keys: AiKeyRepository) : AiRouter {
    override fun routeFor(capability: AiCapability): Flow<AiRoute> = when (capability) {
        AiCapability.TextAndImages -> keys.hasClaudeKey.map { claude -> if (claude) AiRoute.Claude else AiRoute.None }
        AiCapability.YouTubeVideo -> combine(keys.hasGeminiKey, keys.hasClaudeKey) { gemini, claude ->
            when {
                gemini -> AiRoute.Gemini
                claude -> AiRoute.Claude
                else -> AiRoute.None
            }
        }
    }
}
