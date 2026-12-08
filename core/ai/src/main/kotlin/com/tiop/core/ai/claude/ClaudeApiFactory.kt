package com.tiop.core.ai.claude

/** Gives the [ClaudeApi] a key opens. */
internal interface ClaudeApiFactory {
    /** Returns the API opened by [key], the same one while the key does not change. */
    fun create(key: String): ClaudeApi
}
