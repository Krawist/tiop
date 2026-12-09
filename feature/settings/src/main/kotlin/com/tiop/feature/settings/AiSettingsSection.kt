package com.tiop.feature.settings

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.tiop.core.ai.KeyCheck
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.SettingsValueTone
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopSaveField
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopSelectOption
import com.tiop.core.design.component.TiopSettingsRow
import com.tiop.core.design.component.TiopSettingsSection
import com.tiop.core.design.theme.TiopTheme
import kotlinx.coroutines.launch

/**
 * Draws « Intelligence artificielle »: Claude, Gemini and the phone's own model, each with whether it is ready, the
 * Claude model once its key is saved. Each row opens its sheet with [onOpen].
 */
@Composable
internal fun AiSection(ai: AiSettings, onOpen: (SettingsSheet) -> Unit) {
    val palette = TiopTheme.palette
    val missing = stringResource(R.string.settings_ai_key_add)
    TiopSettingsSection(title = stringResource(R.string.settings_ai)) {
        TiopCard {
            TiopSettingsRow(
                label = stringResource(R.string.settings_ai_claude),
                icon = DesignR.drawable.ic_sparkle,
                tileColor = palette.amber,
                value = if (ai.hasClaudeKey) claudeModelName(ai.claudeModel) else missing,
                valueTone = if (ai.hasClaudeKey) SettingsValueTone.Status else SettingsValueTone.Action,
                onClick = { onOpen(SettingsSheet.Claude) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.settings_ai_gemini),
                icon = DesignR.drawable.ic_play,
                tileColor = palette.red,
                value = if (ai.hasGeminiKey) stringResource(R.string.settings_ai_key_saved) else missing,
                valueTone = if (ai.hasGeminiKey) SettingsValueTone.Status else SettingsValueTone.Action,
                onClick = { onOpen(SettingsSheet.Gemini) },
            )
            TiopSettingsRow(
                label = stringResource(R.string.settings_ai_phone),
                icon = DesignR.drawable.ic_phone,
                tileColor = palette.inkMuted,
                value = stringResource(R.string.settings_ai_phone_later),
                last = true,
                onClick = { onOpen(SettingsSheet.PhoneAi) },
            )
        }
    }
}

/** Returns the short name of the Claude model of [id], such as « Fable 5.2 », or [id] for a model not listed. */
private fun claudeModelName(id: String): String =
    // The row is already named « Claude »: the value keeps the rest of the name.
    ClaudeModel.entries.firstOrNull { it.id == id }?.title?.removePrefix("Claude ") ?: id

/**
 * Draws the sheet of the provider of [sheet]: what it does, its key and, for Claude, the model. A key is typed hidden,
 * checked before it is saved, and never shown again; once saved it can be removed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AiSheet(sheet: SettingsSheet, ai: AiSettings, actions: SettingsActions, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }
    val (title, subtitle) = when (sheet) {
        SettingsSheet.Claude -> R.string.settings_ai_claude to R.string.settings_ai_claude_use
        SettingsSheet.Gemini -> R.string.settings_ai_gemini to R.string.settings_ai_gemini_use
        else -> R.string.settings_ai_phone to R.string.settings_ai_phone_use
    }
    TiopBottomSheet(
        title = stringResource(title),
        subtitle = stringResource(subtitle),
        onDismiss = onDismiss,
        sheetState = sheetState,
    ) {
        when (sheet) {
            SettingsSheet.Claude -> {
                KeySettings(
                    sheet = sheet,
                    saved = ai.hasClaudeKey,
                    save = actions::saveClaudeKey,
                    onClear = actions::clearClaudeKey,
                    onSaved = close,
                )
                ClaudeModels(selected = ai.claudeModel, onSelect = actions::onClaudeModelSelected)
            }
            SettingsSheet.Gemini -> KeySettings(
                sheet = sheet,
                saved = ai.hasGeminiKey,
                save = actions::saveGeminiKey,
                onClear = actions::clearGeminiKey,
                onSaved = close,
            )
            else -> Text(
                text = stringResource(R.string.settings_ai_phone_details),
                style = TiopTheme.type.body,
                color = TiopTheme.palette.ink,
            )
        }
    }
}

/**
 * Draws the key of the provider of [sheet]: a hidden field that [save]s it, saying why a key is refused or that the
 * provider cannot be reached, and, once a key is [saved], « Supprimer la clé ».
 */
@Composable
private fun KeySettings(
    sheet: SettingsSheet,
    saved: Boolean,
    save: suspend (String) -> KeyCheck,
    onClear: () -> Unit,
    onSaved: () -> Unit,
) {
    val claude = sheet == SettingsSheet.Claude
    val placeholder = stringResource(
        if (claude) R.string.settings_ai_claude_placeholder else R.string.settings_ai_gemini_placeholder,
    )
    val refused = stringResource(if (claude) R.string.settings_ai_key_refused else R.string.settings_ai_gemini_refused)
    val unreachable = stringResource(R.string.settings_ai_key_unreachable)
    TiopSaveField(
        label = stringResource(if (saved) R.string.settings_ai_key_replace else R.string.settings_ai_key),
        initial = "",
        onSave = { text ->
            when (save(text)) {
                KeyCheck.Accepted -> null
                KeyCheck.Refused -> refused
                KeyCheck.Unreachable -> unreachable
            }
        },
        onSaved = onSaved,
        placeholder = placeholder,
        secret = true,
        focus = !saved,
    )
    if (saved) {
        TiopSecondaryButton(
            text = stringResource(R.string.settings_ai_key_remove),
            onClick = {
                onClear()
                onSaved()
            },
        )
    }
}

/** Draws the Claude models, from the most capable to the cheapest, the [selected] one ticked; a touch saves it. */
@Composable
private fun ClaudeModels(selected: String, onSelect: (String) -> Unit) {
    TiopSection(title = stringResource(R.string.settings_ai_claude_model)) {
        TiopCard {
            ClaudeModel.entries.forEach { model ->
                TiopSelectOption(
                    option = SelectOption(value = model.id, title = model.title, subtitle = claudeModelUse(model)),
                    selected = model.id == selected,
                    onClick = { onSelect(model.id) },
                )
            }
        }
    }
}

/** Returns what the Claude [model] is good for, such as « Le plus capable, le plus cher ». */
@Composable
private fun claudeModelUse(model: ClaudeModel): String = stringResource(
    when (model) {
        ClaudeModel.Fable -> R.string.settings_ai_model_fable
        ClaudeModel.Opus -> R.string.settings_ai_model_opus
        ClaudeModel.Sonnet -> R.string.settings_ai_model_sonnet
        ClaudeModel.Haiku -> R.string.settings_ai_model_haiku
    },
)
