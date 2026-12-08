package com.tiop.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopAddChip
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopRemovableChip
import com.tiop.core.design.component.TiopSelectOption
import com.tiop.core.design.component.TiopTextField
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Preparation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The search waits for the user to stop typing a moment before it runs.
private const val SEARCH_DELAY_MILLIS = 250L

/** Draws « Jamais dans mes plats »: a chip per food kept out, which removes it, and « Ajouter » ([onAdd]). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExclusionSection(exclusions: List<Exclusion>, onRemove: (Exclusion) -> Unit, onAdd: () -> Unit) {
    SettingsSection(title = stringResource(R.string.settings_exclusions)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        ) {
            exclusions.forEach { exclusion ->
                val name = exclusionName(exclusion)
                TiopRemovableChip(
                    text = name,
                    removeLabel = stringResource(R.string.settings_exclusion_remove, name),
                    onRemove = { onRemove(exclusion) },
                )
            }
            TiopAddChip(text = stringResource(R.string.settings_exclusion_add), onClick = onAdd)
        }
    }
}

/** Returns how a food kept out is written, such as « Piment » or « Oignon cru ». */
@Composable
private fun exclusionName(exclusion: Exclusion): String = when (exclusion.preparation) {
    Preparation.Raw -> stringResource(R.string.settings_exclusion_raw, exclusion.ingredientName)
    Preparation.Cooked -> stringResource(R.string.settings_exclusion_cooked, exclusion.ingredientName)
    null -> exclusion.ingredientName
}

/**
 * A sheet to keep a food out of the dishes: first a search of the ingredients, then whether it is out in every form
 * or only raw. Choosing the second closes the sheet and saves through [actions].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExclusionSheet(actions: SettingsActions, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var picked by remember { mutableStateOf<Ingredient?>(null) }
    TiopBottomSheet(
        title = stringResource(R.string.settings_exclusion_sheet_title),
        subtitle = stringResource(R.string.settings_exclusion_sheet_subtitle),
        onDismiss = onDismiss,
        sheetState = sheetState,
    ) {
        val ingredient = picked
        if (ingredient == null) {
            IngredientSearch(search = actions::searchIngredients, onPick = { picked = it })
        } else {
            TiopCard {
                listOf(null, Preparation.Raw).forEach { preparation ->
                    TiopSelectOption(
                        option = SelectOption(
                            value = preparation,
                            title = stringResource(
                                if (preparation ==
                                    null
                                ) {
                                    R.string.settings_exclusion_always
                                } else {
                                    R.string.settings_exclusion_raw_only
                                },
                                ingredient.name,
                            ),
                        ),
                        selected = false,
                        onClick = {
                            actions.addExclusion(ingredientId = ingredient.id, preparation = preparation)
                            scope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        },
                    )
                }
            }
        }
    }
}

/** Draws a field to search an ingredient with [search] and the ingredients found, each picked with [onPick]. */
@Composable
private fun IngredientSearch(search: suspend (String) -> List<Ingredient>, onPick: (Ingredient) -> Unit) {
    var text by remember { mutableStateOf("") }
    var found by remember { mutableStateOf(emptyList<Ingredient>()) }
    LaunchedEffect(text) {
        delay(SEARCH_DELAY_MILLIS)
        found = search(text)
    }
    TiopTextField(
        value = text,
        onValueChange = { text = it },
        label = stringResource(R.string.settings_exclusion_search),
        placeholder = stringResource(R.string.settings_exclusion_search_placeholder),
    )
    if (found.isEmpty()) {
        if (text.isNotBlank()) {
            Text(
                text = stringResource(R.string.settings_exclusion_none_found),
                style = TiopTheme.type.subtitle,
                color = TiopTheme.inkMuted,
            )
        }
    } else {
        TiopCard {
            found.forEach { ingredient ->
                TiopListRow(label = ingredient.name, last = ingredient == found.last(), onClick = {
                    onPick(ingredient)
                })
            }
        }
    }
}
