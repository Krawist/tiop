package com.tiop.feature.settings.exclusions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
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
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSegmentedControl
import com.tiop.core.design.component.TiopSelectOption
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Preparation
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.settings.R
import com.tiop.feature.settings.SettingsSection
import io.github.krawist.design.glass.GlassScreen

/** « Jamais dans mes plats » with the state of its [viewModel]. */
@Composable
internal fun ExclusionsRoute(onBack: () -> Unit, viewModel: ExclusionsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    ExclusionsScreen(
        uiState = uiState,
        actions = ExclusionsActions(
            onQueryChange = viewModel::onQueryChange,
            onToggle = viewModel::onToggle,
            onToggleAll = viewModel::onToggleAll,
            onRawOnlyChange = viewModel::onRawOnlyChange,
            onExclude = {
                // The search is done: the keyboard goes down with it.
                focus.clearFocus()
                viewModel.onExclude()
            },
            onRemove = viewModel::onRemove,
        ),
        onBack = onBack,
    )
}

/**
 * « Jamais dans mes plats »: a search of the foods, whose variants are ticked together or one by one and kept out in
 * every form or only raw; without a search, the foods kept out, each removed in one touch.
 */
@Composable
internal fun ExclusionsScreen(
    uiState: ExclusionsUiState,
    actions: ExclusionsActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
    ) {
        TiopTopBar(
            title = stringResource(R.string.exclusions_title),
            backLabel = stringResource(R.string.settings_back),
            onBack = onBack,
        )
        TiopTextField(
            value = uiState.query,
            onValueChange = actions.onQueryChange,
            label = stringResource(R.string.exclusions_search),
            placeholder = stringResource(R.string.exclusions_search_placeholder),
        )
        if (uiState.query.isBlank()) {
            ExcludedFoods(groups = uiState.groups, onRemove = actions.onRemove)
        } else {
            SearchResults(uiState = uiState, actions = actions)
        }
    }
}

/** Draws the foods kept out, each with its variants and a touch that lets it back; a line when there is none. */
@Composable
private fun ExcludedFoods(groups: List<ExclusionGroup>?, onRemove: (ExclusionGroup) -> Unit) {
    when {
        groups == null -> Unit
        groups.isEmpty() -> Text(
            text = stringResource(R.string.exclusions_none),
            style = TiopTheme.type.body,
            color = TiopTheme.inkMuted,
        )
        else -> SettingsSection(title = stringResource(R.string.exclusions_kept_out)) {
            TiopCard {
                groups.forEach { group ->
                    TiopListRow(
                        label = groupName(group),
                        subtitle = pluralStringResource(
                            R.plurals.exclusions_variants,
                            group.exclusions.size,
                            group.exclusions.size,
                        ),
                        value = stringResource(R.string.exclusions_remove),
                        last = group == groups.last(),
                        onClick = { onRemove(group) },
                    )
                }
            }
        }
    }
}

/** Returns how a food kept out is written: « Piment », or « Oignon cru » when only raw. */
@Composable
private fun groupName(group: ExclusionGroup): String = when (group.preparation) {
    Preparation.Raw -> stringResource(R.string.exclusions_raw_name, group.name)
    Preparation.Cooked -> stringResource(R.string.exclusions_cooked_name, group.name)
    null -> group.name
}

/**
 * Draws the variants found: « Tous les « piment » » first, which ticks them all, then each one; then whether they are
 * kept out in every form or only raw, and « Exclure · n ».
 */
@Composable
private fun SearchResults(uiState: ExclusionsUiState, actions: ExclusionsActions) {
    val results = uiState.results
    if (results.isEmpty()) {
        Text(
            text = stringResource(R.string.exclusions_nothing_found),
            style = TiopTheme.type.body,
            color = TiopTheme.inkMuted,
        )
    } else {
        TiopCard {
            TiopSelectOption(
                option = SelectOption(
                    value = Unit,
                    title = stringResource(R.string.exclusions_all, uiState.query.trim()),
                    subtitle = pluralStringResource(R.plurals.exclusions_variants, results.size, results.size),
                ),
                selected = uiState.selected.size == results.size,
                onClick = actions.onToggleAll,
                multiple = true,
            )
            results.forEach { ingredient ->
                TiopSelectOption(
                    option = SelectOption(value = ingredient.id, title = ingredient.name),
                    selected = ingredient.id in uiState.selected,
                    onClick = { actions.onToggle(ingredient) },
                    multiple = true,
                )
            }
        }
        TiopSegmentedControl(
            options = listOf(stringResource(R.string.exclusions_always), stringResource(R.string.exclusions_raw_only)),
            selected = if (uiState.rawOnly) 1 else 0,
            onSelect = { actions.onRawOnlyChange(it == 1) },
        )
        TiopPrimaryButton(
            text = stringResource(R.string.exclusions_exclude, uiState.selected.size),
            onClick = actions.onExclude,
            enabled = uiState.selected.isNotEmpty(),
        )
    }
}

@Preview(heightDp = 800)
@Composable
private fun ExclusionsScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            ExclusionsScreen(
                uiState = ExclusionsUiState(
                    groups = listOf(
                        ExclusionGroup(
                            name = "Piment",
                            preparation = null,
                            exclusions = listOf(
                                Exclusion(
                                    ingredientId = "a",
                                    ingredientName = "Piment, frais, cru",
                                    preparation = null,
                                    group = "Piment",
                                ),
                                Exclusion(
                                    ingredientId = "b",
                                    ingredientName = "Piment rouge, séché",
                                    preparation = null,
                                    group = "Piment",
                                ),
                            ),
                        ),
                    ),
                    query = "piment",
                    results = listOf(
                        Ingredient(
                            id = "a",
                            name = "Piment, frais, cru",
                            category = IngredientCategory.Condiment,
                            nutrients = emptyMap(),
                            sugars = null,
                            addedSugar = false,
                            densityGramsPerMl = null,
                            pieceGrams = null,
                            source = IngredientSource.Fao,
                            sourceCode = "a",
                        ),
                    ),
                    selected = setOf("a"),
                    rawOnly = false,
                ),
                actions = ExclusionsActions(
                    onQueryChange = {},
                    onToggle = {},
                    onToggleAll = {},
                    onRawOnlyChange = {},
                    onExclude = {},
                    onRemove = {},
                ),
                onBack = {},
            )
        }
    }
}
