package com.tiop.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import java.time.DayOfWeek

/** « Réglages » with the state of its [viewModel]. */
@Composable
internal fun SettingsRoute(
    onBack: () -> Unit,
    onOpenHealth: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenHealth = onOpenHealth,
        onStyleSelected = viewModel::onStyleSelected,
    )
}

/**
 * « Réglages »: « Toi » with the row « Santé et nutrition », « Affichage » with the row « Style d'affichage », which
 * opens the choice between « Classique » and « Verre », and « Liens » with the state of Samsung Health.
 */
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onOpenHealth: () -> Unit,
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
        SettingsSection(title = stringResource(R.string.settings_you)) {
            TiopCard {
                TiopListRow(
                    label = stringResource(R.string.settings_health),
                    value = uiState.profile?.let { profileSummary(it) },
                    last = true,
                    onClick = onOpenHealth,
                )
            }
        }
        SettingsSection(title = stringResource(R.string.settings_display)) {
            TiopCard {
                TiopListRow(
                    label = stringResource(R.string.settings_style),
                    value = uiState.style?.let { styleName(it) },
                    last = true,
                    onClick = { styleSheetOpen = true },
                )
            }
        }
        LinksSection(profile = uiState.profile, onOpenHealth = onOpenHealth)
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

/** Draws « Liens »: whether the meals are sent to Samsung Health, a row that opens « Santé et nutrition ». */
@Composable
private fun LinksSection(profile: NutritionProfile?, onOpenHealth: () -> Unit) {
    SettingsSection(title = stringResource(R.string.settings_links)) {
        TiopCard {
            TiopListRow(
                label = stringResource(R.string.settings_samsung_health),
                value = profile?.let {
                    val state = if (it.sendToHealthConnect) {
                        R.string.settings_samsung_health_on
                    } else {
                        R.string.settings_samsung_health_off
                    }
                    stringResource(state)
                },
                last = true,
                onClick = onOpenHealth,
            )
        }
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
            SettingsScreen(
                uiState = SettingsUiState(
                    style = style,
                    profile = NutritionProfile(
                        weightKg = 72.0,
                        heightCm = 174.0,
                        ageYears = 27,
                        sex = Sex.Male,
                        sportDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY),
                        goal = NutritionGoal.Maintain,
                        sendToHealthConnect = true,
                    ),
                ),
                onBack = {},
                onOpenHealth = {},
                onStyleSelected = {},
            )
        }
    }
}
