package com.tiop.feature.recipes.pantry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopAskField
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.component.rememberDictation
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.pantry.PantryGroup
import com.tiop.core.engine.pantry.PantryItem
import com.tiop.feature.recipes.R
import io.github.krawist.design.glass.GlassScreen

/** « Ton frigo » with its view model; [onBack] leaves it, [onSeeDishes] shows what its foods make. */
@Composable
internal fun PantryRoute(onBack: () -> Unit, onSeeDishes: () -> Unit, viewModel: PantryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val starter = stringArrayResource(R.array.pantry_starter)
    // An empty fridge starts with the usual foods, unticked, so that the user has something to tick.
    LaunchedEffect(state.loading) { if (!state.loading && state.shelves.isEmpty()) viewModel.onSeed(starter.toList()) }
    PantryScreen(
        state = state,
        actions = PantryActions(
            onBack = onBack,
            onSeeDishes = onSeeDishes,
            onToggle = viewModel::onToggle,
            onAskChange = viewModel::onAskChange,
            onSay = viewModel::onSay,
        ),
    )
}

/**
 * « Ton frigo »: what the user says or types when opening the fridge, the foods by group, each ticked when there,
 * and « Voir ce que je peux cuisiner ». A loader while it loads.
 */
@Composable
internal fun PantryScreen(state: PantryUiState, actions: PantryActions, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
    ) {
        item(key = "top") {
            TiopTopBar(
                title = stringResource(R.string.pantry_title),
                backLabel = stringResource(R.string.recipe_back),
                onBack = actions.onBack,
            )
        }
        item(key = "say") { SayCard(state = state, actions = actions) }
        if (state.loading) {
            item(key = "loading") {
                Box(modifier = Modifier.fillParentMaxWidth(), contentAlignment = Alignment.Center) {
                    TiopLoader(kind = LoaderKind.Thinking)
                }
            }
        } else {
            items(state.shelves, key = { it.group }) { shelf -> Shelf(shelf = shelf, onToggle = actions.onToggle) }
            item(key = "see") {
                TiopPrimaryButton(text = stringResource(R.string.pantry_see_dishes), onClick = actions.onSeeDishes)
            }
        }
    }
}

/** Draws « Ouvre le frigo et dis ce que tu vois » with its field, then what Tiop heard and found. */
@Composable
private fun SayCard(state: PantryUiState, actions: PantryActions) {
    TiopCard {
        Column(
            modifier = Modifier.padding(TiopSpacing.space4),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        ) {
            Text(
                text = stringResource(R.string.pantry_say),
                style = TiopTheme.type.rowStrong,
                color = TiopTheme.palette.ink,
            )
            TiopAskField(
                value = state.ask,
                onValueChange = actions.onAskChange,
                labels = stringResource(R.string.pantry_say_placeholder) to stringResource(R.string.pantry_dictate),
                onSubmit = { actions.onSay(state.ask) },
                onDictate = rememberDictation(onHeard = actions.onSay),
            )
            state.heard?.let { heard ->
                Text(
                    text = stringResource(R.string.pantry_heard, heard),
                    style = TiopTheme.type.row.copy(fontStyle = FontStyle.Italic),
                    color = TiopTheme.palette.ink,
                )
                Text(
                    text = if (state.found == 0) {
                        stringResource(R.string.pantry_found_none)
                    } else {
                        pluralStringResource(R.plurals.pantry_found, state.found, state.found)
                    },
                    style = TiopTheme.type.subtitle,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}

/** Draws the foods of one [shelf], each ticked when there; touching one gives it to [onToggle]. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Shelf(shelf: PantryShelf, onToggle: (PantryItem) -> Unit) {
    TiopSection(title = groupName(shelf.group)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        ) {
            shelf.items.forEach { item ->
                TiopFilterChip(label = item.label, selected = item.present, onClick = { onToggle(item) })
            }
        }
    }
}

/** Returns the name of the [group], such as « Féculents ». */
@Composable
private fun groupName(group: PantryGroup): String = stringResource(
    when (group) {
        PantryGroup.Protein -> R.string.pantry_group_protein
        PantryGroup.Starch -> R.string.pantry_group_starch
        PantryGroup.Vegetable -> R.string.pantry_group_vegetable
        PantryGroup.Other -> R.string.pantry_group_other
    },
)

@Preview(heightDp = 900)
@Composable
private fun PantryScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            PantryScreen(
                state = PantryUiState(
                    loading = false,
                    shelves = listOf(
                        PantryShelf(
                            group = PantryGroup.Protein,
                            items = listOf(
                                PantryItem(ingredientId = "1", label = "Œufs", present = true),
                                PantryItem(ingredientId = "2", label = "Poulet", present = false),
                            ),
                        ),
                        PantryShelf(
                            group = PantryGroup.Starch,
                            items = listOf(PantryItem(ingredientId = "3", label = "Riz", present = true)),
                        ),
                    ),
                    ask = "",
                    heard = "Il y a des œufs et du riz.",
                    found = 2,
                ),
                actions = PantryActions(onBack = {}, onSeeDishes = {}, onToggle = {}, onAskChange = {}, onSay = {}),
            )
        }
    }
}
