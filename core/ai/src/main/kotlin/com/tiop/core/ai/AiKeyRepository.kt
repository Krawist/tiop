package com.tiop.core.ai

import kotlinx.coroutines.flow.Flow

/**
 * The keys of the AI providers, given by the user in Réglages. They stay on the phone, encrypted by a key of the
 * Android Keystore, and are never shown again once saved.
 */
interface AiKeyRepository {
    /** Whether a Claude key is saved. */
    val hasClaudeKey: Flow<Boolean>

    /** Whether a Gemini key is saved. */
    val hasGeminiKey: Flow<Boolean>

    /** Returns the saved Claude key, or `null` when none is or it cannot be read back. */
    suspend fun claudeKey(): String?

    /** Returns the saved Gemini key, or `null` when none is or it cannot be read back. */
    suspend fun geminiKey(): String?

    /** Checks [key] with Anthropic, without the spaces around it, and saves it once accepted. */
    suspend fun saveClaudeKey(key: String): KeyCheck

    /** Saves [key] as the Gemini key when it looks like one; it is checked the first time a video is read. */
    suspend fun saveGeminiKey(key: String): KeyCheck

    /** Forgets the Claude key. */
    suspend fun clearClaudeKey()

    /** Forgets the Gemini key. */
    suspend fun clearGeminiKey()
}
