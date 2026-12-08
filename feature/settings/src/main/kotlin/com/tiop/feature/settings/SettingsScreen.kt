package com.tiop.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSingleSelectSheet
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

/** « Réglages » with the state of its [viewModel]. */
@Composable
internal fun SettingsRoute(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(uiState = uiState, onBack = onBack, onStyleSelected = viewModel::onStyleSelected)
}

/**
 * « Réglages »: the section « Affichage » and its row « Style d'affichage », which opens the choice between
 * « Classique » and « Verre ».
 */
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onStyleSelected: (TiopStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    var styleSheetOpen by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(horizontal = TiopSpacing.space4, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space6),
    ) {
        TiopTopBar(
            title = stringResource(R.string.settings_title),
            backLabel = stringResource(R.string.settings_back),
            onBack = onBack,
        )
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            Text(
                text = stringResource(R.string.settings_display),
                style = TiopTheme.type.label,
                color = TiopTheme.inkMuted,
                modifier = Modifier.semantics { heading() },
            )
            TiopCard {
                TiopListRow(
                    label = stringResource(R.string.settings_style),
                    value = uiState.style?.let { styleName(it) },
                    last = true,
                    onClick = { styleSheetOpen = true },
                )
            }
        }
    }
    val style = uiState.style
    if (styleSheetOpen && style != null) {
        TiopSingleSelectSheet(
            title = stringResource(R.string.settings_style),
            subtitle = stringResource(R.string.settings_style_sheet_subtitle),
            options = TiopStyle.entries.map { styleOption(it) },
            selected = style,
            onSelect = onStyleSelected,
            onDismiss = { styleSheetOpen = false },
        )
    }
}

/** Returns the name the user reads for [style]. */
@Composable
private fun styleName(style: TiopStyle): String = when (style) {
    TiopStyle.Classic -> stringResource(R.string.settings_style_classic)
    TiopStyle.Glass -> stringResource(R.string.settings_style_glass)
}

/** Returns the choice of [style] in the sheet, with its name and what it looks like. */
@Composable
private fun styleOption(style: TiopStyle): SelectOption<TiopStyle> = SelectOption(
    value = style,
    title = styleName(style),
    subtitle = when (style) {
        TiopStyle.Classic -> stringResource(R.string.settings_style_classic_subtitle)
        TiopStyle.Glass -> stringResource(R.string.settings_style_glass_subtitle)
    },
)

@Preview
@Composable
private fun SettingsScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            SettingsScreen(uiState = SettingsUiState(style = style), onBack = {}, onStyleSelected = {})
        }
    }
}
