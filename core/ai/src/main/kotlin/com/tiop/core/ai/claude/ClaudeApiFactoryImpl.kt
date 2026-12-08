package com.tiop.core.ai.claude

import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [ClaudeApiFactory]: the last API is kept, with its HTTP client, while its key stays. */
@Singleton
internal class ClaudeApiFactoryImpl @Inject constructor() : ClaudeApiFactory {
    private var last: Pair<String, AnthropicClaudeApi>? = null

    @Synchronized
    override fun create(key: String): ClaudeApi =
        last?.takeIf { it.first == key }?.second ?: AnthropicClaudeApi(key).also { api ->
            last?.second?.close()
            last = key to api
        }
}
