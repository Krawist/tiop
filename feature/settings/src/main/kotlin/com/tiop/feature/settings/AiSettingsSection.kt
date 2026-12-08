package com.tiop.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.ai.KeyCheck
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopListRow

/**
 * Draws « Intelligence artificielle »: Claude with its model and whether its key is saved, Gemini for the videos, and
 * the phone's own model, which comes later. Each row opens its entry with [onOpen].
 */
@Composable
internal fun AiSection(ai: AiSettings, onOpen: (SettingsSheet) -> Unit) {
    SettingsSection(title = stringResource(R.string.settings_ai)) {
        TiopCard {
            TiopListRow(
                label = stringResource(R.string.settings_ai_claude),
                value = stringResource(
                    if (ai.hasClaudeKey) R.string.settings_ai_key_saved else R.string.settings_ai_key_add,
                ),
                onClick = { onOpen(SettingsSheet.ClaudeKey) },
            )
            TiopListRow(
                label = stringResource(R.string.settings_ai_claude_model),
                value = ai.claudeModel,
                onClick = { onOpen(SettingsSheet.ClaudeModel) },
            )
            TiopListRow(
                label = stringResource(R.string.settings_ai_gemini),
                value = stringResource(
                    if (ai.hasGeminiKey) R.string.settings_ai_gemini_saved else R.string.settings_ai_gemini_add,
                ),
                onClick = { onOpen(SettingsSheet.GeminiKey) },
            )
            TiopListRow(
                label = stringResource(R.string.settings_ai_phone),
                value = stringResource(R.string.settings_ai_phone_later),
                last = true,
            )
        }
    }
}

/**
 * Draws the entry of a key or of the Claude [model] for [sheet]. A key is checked before it is saved, typed hidden,
 * and never shown again: its entry starts empty.
 */
@Composable
internal fun AiSheet(sheet: SettingsSheet, model: String, actions: SettingsActions, onDismiss: () -> Unit) {
    val refused = stringResource(R.string.settings_ai_key_refused)
    val unreachable = stringResource(R.string.settings_ai_key_unreachable)
    val geminiRefused = stringResource(R.string.settings_ai_gemini_refused)
    val emptyModel = stringResource(R.string.settings_ai_model_empty)
    when (sheet) {
        SettingsSheet.ClaudeKey -> TiopEntrySheet(
            title = stringResource(R.string.settings_ai_claude_key),
            initial = "",
            onSave = { text ->
                when (actions.saveClaudeKey(text)) {
                    KeyCheck.Accepted -> null
                    KeyCheck.Refused -> refused
                    KeyCheck.Unreachable -> unreachable
                }
            },
            onDismiss = onDismiss,
            secret = true,
        )
        SettingsSheet.GeminiKey -> TiopEntrySheet(
            title = stringResource(R.string.settings_ai_gemini_key),
            initial = "",
            onSave = { text -> geminiRefused.takeUnless { actions.saveGeminiKey(text) == KeyCheck.Accepted } },
            onDismiss = onDismiss,
            secret = true,
        )
        else -> TiopEntrySheet(
            title = stringResource(R.string.settings_ai_claude_model),
            initial = model,
            onSave = { text -> emptyModel.takeUnless { actions.saveClaudeModel(text) } },
            onDismiss = onDismiss,
        )
    }
}
