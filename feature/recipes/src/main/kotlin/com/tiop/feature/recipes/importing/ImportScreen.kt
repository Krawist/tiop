package com.tiop.feature.recipes.importing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.data.importing.AiProvider
import com.tiop.core.data.importing.ImportOutcome
import com.tiop.core.data.importing.ImportStep
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.recipes.R
import io.github.krawist.design.glass.GlassScreen

/**
 * « Importer une recette » with its view model; [onBack] leaves it while the import goes on, [onOpenRecipe] opens the
 * recipe once imported and [onOpenSettings] opens Réglages for a missing key.
 */
@Composable
internal fun ImportRoute(
    onBack: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ImportViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // While the screen shows, the recipe opens here: the import needs no notification.
    DisposableEffect(Unit) {
        ImportWork.screenShown = true
        onDispose { ImportWork.screenShown = false }
    }
    val imported = (state.outcome as? ImportOutcome.Imported)?.dishId
    LaunchedEffect(imported) { imported?.let(onOpenRecipe) }
    ImportScreen(state = state, onBack = onBack, onRetry = viewModel::onRetry, onOpenSettings = onOpenSettings)
}

/**
 * « Importer une recette »: what is read and where it comes from, the steps reached, then « Continuer en
 * arrière-plan », or why the import stopped with what to do.
 */
@Composable
internal fun ImportScreen(
    state: ImportUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding().padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.import_title),
            backLabel = stringResource(R.string.recipe_back),
            onBack = onBack,
        )
        state.origin?.let { Text(text = it, style = TiopTheme.type.label, color = TiopTheme.inkMuted) }
        when (val outcome = state.outcome) {
            null, is ImportOutcome.Imported -> Reading(state = state)
            else -> Stopped(outcome = outcome)
        }
        ImportSteps(state = state)
        when (state.outcome) {
            null, is ImportOutcome.Imported ->
                TiopSecondaryButton(text = stringResource(R.string.import_background), onClick = onBack)
            ImportOutcome.Unreachable -> TiopPrimaryButton(
                text = stringResource(R.string.import_retry),
                onClick = onRetry,
            )
            is ImportOutcome.NeedsKey ->
                TiopPrimaryButton(text = stringResource(R.string.import_open_settings), onClick = onOpenSettings)
            ImportOutcome.NotARecipe -> TiopSecondaryButton(
                text = stringResource(R.string.import_close),
                onClick = onBack,
            )
        }
    }
}

/** Draws what Tiop is reading, with the mascot at work, and how long it takes. */
@Composable
private fun Reading(state: ImportUiState) {
    TiopCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(TiopSpacing.space4),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TiopLoader(kind = LoaderKind.Importing)
            Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
                Text(
                    text = stringResource(
                        when (state.kind) {
                            ImportKind.Video -> R.string.import_reading_video
                            ImportKind.Page -> R.string.import_reading_page
                            ImportKind.Photo -> R.string.import_reading_photo
                        },
                    ),
                    style = TiopTheme.type.rowStrong,
                    color = TiopTheme.palette.ink,
                )
                Text(
                    text = stringResource(R.string.import_wait),
                    style = TiopTheme.type.bodySmall,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}

/** Draws why the import stopped: no recipe, a key to add, or no connection. */
@Composable
private fun Stopped(outcome: ImportOutcome) {
    val text = when (outcome) {
        ImportOutcome.NotARecipe -> R.string.import_not_recipe
        ImportOutcome.Unreachable -> R.string.import_unreachable
        is ImportOutcome.NeedsKey -> when (outcome.provider) {
            AiProvider.Claude -> R.string.import_needs_claude
            AiProvider.Gemini -> R.string.import_needs_gemini
        }
        is ImportOutcome.Imported -> R.string.import_ready_text
    }
    TiopCard {
        Text(
            text = stringResource(text),
            style = TiopTheme.type.body,
            color = TiopTheme.palette.ink,
            modifier = Modifier.padding(TiopSpacing.space4),
        )
    }
}

/** Draws the steps of the import, each marked once reached. */
@Composable
private fun ImportSteps(state: ImportUiState) {
    val found = when (state.kind) {
        ImportKind.Video -> R.string.import_step_found_video
        ImportKind.Page -> R.string.import_step_found_page
        ImportKind.Photo -> R.string.import_step_found_photo
    }
    val rows = listOf(
        found to ImportStep.Found,
        R.string.import_step_recipe to ImportStep.Recipe,
        R.string.import_step_lines to ImportStep.Recipe,
        R.string.import_step_portions to ImportStep.Lines,
        R.string.import_step_nutrition to ImportStep.Saved,
    )
    TiopCard {
        rows.forEachIndexed { index, (label, step) ->
            val done = step in state.reached
            TiopListRow(
                label = stringResource(label),
                value = if (done) stringResource(R.string.import_step_done) else null,
                valueColor = TiopTheme.palette.greenInk.takeIf { done },
                last = index == rows.lastIndex,
            )
        }
    }
}

@Preview
@Composable
private fun ImportScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            ImportScreen(
                state = ImportUiState(
                    kind = ImportKind.Video,
                    origin = "youtu.be",
                    reached = listOf(ImportStep.Found, ImportStep.Recipe),
                    outcome = null,
                ),
                onBack = {},
                onRetry = {},
                onOpenSettings = {},
            )
        }
    }
}
