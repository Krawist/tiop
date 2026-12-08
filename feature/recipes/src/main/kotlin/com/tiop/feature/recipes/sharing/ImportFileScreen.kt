package com.tiop.feature.recipes.sharing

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopPrimaryButton
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopSelectOption
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.mascot.LoaderKind
import com.tiop.core.design.mascot.TiopLoader
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.sources.share.SharedBundle
import com.tiop.feature.recipes.R

/** « Un partage » with its view model: the content of a Tiop file a friend sent; [onClose] leaves it. */
@Composable
internal fun ImportFileRoute(onClose: () -> Unit, viewModel: ImportFileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.share_title),
            backLabel = stringResource(R.string.recipe_back),
            onBack = onClose,
        )
        val bundle = state.bundle
        when {
            state.loading -> TiopLoader(kind = LoaderKind.Importing)
            bundle == null -> Message(stringResource(R.string.share_not_tiop))
            state.added != null -> {
                Message(pluralStringResource(R.plurals.share_added, state.added ?: 0, state.added ?: 0))
                TiopPrimaryButton(text = stringResource(R.string.import_close), onClick = onClose)
            }
            else -> {
                Message(stringResource(R.string.share_intro))
                Content(bundle = bundle, chosen = state.chosen, onToggle = viewModel::onToggle)
                TiopPrimaryButton(text = stringResource(R.string.share_import), onClick = viewModel::onImport)
                TiopSecondaryButton(text = stringResource(R.string.import_close), onClick = onClose)
            }
        }
    }
}

/** Draws what the [bundle] holds, each thing ticked when [chosen]; [onToggle] keeps it or takes it out. */
@Composable
private fun Content(bundle: SharedBundle, chosen: Set<String>, onToggle: (String) -> Unit) {
    val groups = listOf(
        R.string.share_recipes to bundle.recipes.map { it.dish.id to it.dish.name },
        R.string.share_collections to bundle.collections.map { ImportFileViewModel.collectionKey(it.name) to it.name },
        R.string.share_places to bundle.places.map { ImportFileViewModel.placeKey(it.name) to it.name },
    )
    groups.filter { (_, items) -> items.isNotEmpty() }.forEach { (title, items) ->
        TiopSection(title = stringResource(title)) {
            items.forEach { (key, name) ->
                TiopSelectOption(
                    option = SelectOption(value = key, title = name),
                    selected = key in chosen,
                    onClick = { onToggle(key) },
                    multiple = true,
                )
            }
        }
    }
}

/** Draws one sentence of the page. */
@Composable
private fun Message(text: String) {
    Text(text = text, style = TiopTheme.type.body, color = TiopTheme.palette.ink)
}
