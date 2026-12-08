package com.tiop.core.ai

import com.tiop.core.ai.claude.ClaudeApiFactory
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.data.security.SecretCipher
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Default implementation for [AiKeyRepository]: the encrypted keys in the preferences. */
@Singleton
internal class AiKeyRepositoryImpl @Inject constructor(
    private val preferences: UserPreferencesRepository,
    private val cipher: SecretCipher,
    private val claude: ClaudeApiFactory,
) : AiKeyRepository {
    override val hasClaudeKey: Flow<Boolean> = preferences.claudeKey.map { it != null }

    override val hasGeminiKey: Flow<Boolean> = preferences.geminiKey.map { it != null }

    override suspend fun claudeKey(): String? = preferences.claudeKey.first()?.let { cipher.decrypt(it) }

    override suspend fun geminiKey(): String? = preferences.geminiKey.first()?.let { cipher.decrypt(it) }

    override suspend fun saveClaudeKey(key: String): KeyCheck {
        val trimmed = key.trim()
        // A text that is not an Anthropic key is refused without being sent anywhere.
        val check = if (trimmed.startsWith(ANTHROPIC_PREFIX)) {
            claude.create(trimmed).check(model = preferences.claudeModel.first())
        } else {
            KeyCheck.Refused
        }
        if (check == KeyCheck.Accepted) preferences.setClaudeKey(cipher.encrypt(trimmed))
        return check
    }

    override suspend fun saveGeminiKey(key: String): KeyCheck {
        val trimmed = key.trim()
        val check = if (trimmed.startsWith(GOOGLE_PREFIX)) KeyCheck.Accepted else KeyCheck.Refused
        if (check == KeyCheck.Accepted) preferences.setGeminiKey(cipher.encrypt(trimmed))
        return check
    }

    override suspend fun clearClaudeKey() {
        preferences.setClaudeKey(null)
    }

    override suspend fun clearGeminiKey() {
        preferences.setGeminiKey(null)
    }

    private companion object {
        const val ANTHROPIC_PREFIX = "sk-ant-"
        const val GOOGLE_PREFIX = "AIza"
    }
}
