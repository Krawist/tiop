package com.tiop.feature.recipes.collections

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.engine.model.RecipeCollection
import com.tiop.feature.recipes.R

/**
 * Draws the collections as chips, one to choose as a filter, then « Partager » ([onShare]), « Renommer » and
 * « Supprimer la collection » for the one chosen; nothing when the user has no collection.
 */
@Composable
internal fun CollectionChips(
    state: CollectionsUiState,
    viewModel: CollectionsViewModel,
    onShare: (RecipeCollection) -> Unit,
) {
    var renaming by rememberSaveable { mutableStateOf(false) }
    if (state.collections.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                state.collections.forEach { collection ->
                    TiopFilterChip(
                        label = collection.name,
                        selected = collection.id == state.selected?.id,
                        onClick = { viewModel.onSelect(collection.id) },
                    )
                }
            }
            state.selected?.let { selected ->
                Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
                    TiopTextLink(text = stringResource(R.string.share_collection), onClick = { onShare(selected) })
                    TiopTextLink(text = stringResource(R.string.collections_rename), onClick = { renaming = true })
                    TiopTextLink(text = stringResource(R.string.collections_delete), onClick = viewModel::onDelete)
                }
            }
        }
    }
    state.selected?.takeIf { renaming }?.let { collection ->
        val empty = stringResource(R.string.collections_empty_name)
        TiopEntrySheet(
            title = stringResource(R.string.collections_rename),
            initial = collection.name,
            onSave = { name -> empty.takeUnless { viewModel.rename(name) } },
            onDismiss = { renaming = false },
        )
    }
}
