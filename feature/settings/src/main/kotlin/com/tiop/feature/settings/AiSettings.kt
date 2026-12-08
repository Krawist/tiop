package com.tiop.feature.settings

/**
 * The AI providers as Réglages shows them.
 *
 * @property hasClaudeKey Whether a Claude key is saved.
 * @property claudeModel The Claude model Tiop asks.
 * @property hasGeminiKey Whether a Gemini key is saved.
 */
internal data class AiSettings(val hasClaudeKey: Boolean, val claudeModel: String, val hasGeminiKey: Boolean)
