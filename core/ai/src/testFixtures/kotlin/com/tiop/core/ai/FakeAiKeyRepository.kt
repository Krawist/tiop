package com.tiop.core.ai

import kotlinx.coroutines.flow.MutableStateFlow

/** An [AiKeyRepository] in memory that accepts every key, unless [check] says otherwise. */
class FakeAiKeyRepository : AiKeyRepository {
    /** What saving a key answers. */
    var check = KeyCheck.Accepted

    /** The saved Claude key. */
    val savedClaudeKey = MutableStateFlow<String?>(null)

    /** The saved Gemini key. */
    val savedGeminiKey = MutableStateFlow<String?>(null)

    override val hasClaudeKey = MutableStateFlow(false)

    override val hasGeminiKey = MutableStateFlow(false)

    override suspend fun claudeKey(): String? = savedClaudeKey.value

    override suspend fun geminiKey(): String? = savedGeminiKey.value

    override suspend fun saveClaudeKey(key: String): KeyCheck {
        if (check == KeyCheck.Accepted) {
            savedClaudeKey.value = key.trim()
            hasClaudeKey.value = true
        }
        return check
    }

    override suspend fun saveGeminiKey(key: String): KeyCheck {
        if (check == KeyCheck.Accepted) {
            savedGeminiKey.value = key.trim()
            hasGeminiKey.value = true
        }
        return check
    }

    override suspend fun clearClaudeKey() {
        savedClaudeKey.value = null
        hasClaudeKey.value = false
    }

    override suspend fun clearGeminiKey() {
        savedGeminiKey.value = null
        hasGeminiKey.value = false
    }
}
