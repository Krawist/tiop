package com.tiop.feature.recipes.collections

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopMultiSelectSheet
import com.tiop.feature.recipes.R

private const val NEW = ""

/**
 * « Ajouter à une collection » for the dish [dishId]: the collections to tick, and « Nouvelle collection », which
 * asks its name; at once when the user has no collection. [onDismiss] closes it.
 */
@Composable
internal fun CollectionSheet(
    dishId: String,
    onDismiss: () -> Unit,
    viewModel: CollectionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var naming by rememberSaveable { mutableStateOf(false) }
    if (naming || state.collections.isEmpty()) {
        val empty = stringResource(R.string.collections_empty_name)
        TiopEntrySheet(
            title = stringResource(R.string.collections_new),
            initial = "",
            onSave = { name -> empty.takeUnless { viewModel.create(name = name, dishId = dishId) } },
            onDismiss = onDismiss,
        )
    } else {
        TiopMultiSelectSheet(
            title = stringResource(R.string.collections_add),
            options = state.collections.map { SelectOption(value = it.id, title = it.name) } +
                SelectOption(value = NEW, title = stringResource(R.string.collections_new)),
            selected = state.collections.filter { dishId in it.dishIds }.map { it.id }.toSet(),
            onConfirm = { ids ->
                viewModel.onPlace(dishId = dishId, collectionIds = ids - NEW)
                if (NEW in ids) naming = true else onDismiss()
            },
            onDismiss = onDismiss,
        )
    }
}
