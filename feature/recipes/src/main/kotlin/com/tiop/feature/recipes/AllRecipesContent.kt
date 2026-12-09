package com.tiop.feature.recipes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopRecipeRow
import com.tiop.core.design.component.TiopSearchField
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.interaction.appear
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.recipes.importing.ImportLink

/**
 * Adds « Toutes les recettes » to the list: the search, the filter chips, then the dishes found by name. Without a
 * search, « Découvrir » fetches a random recipe of the sources and « Importer une recette » imports a link or a photo;
 * with one, the sources can be searched too. The [collections] follow the filters; a [collection] chosen keeps its
 * dishes only.
 */
internal fun LazyListScope.allRecipesContent(
    state: RecipesUiState,
    actions: RecipesActions,
    links: RecipesLinks,
    collection: Set<String>?,
    collections: @Composable () -> Unit,
) {
    spacedItem(key = "search") {
        TiopSearchField(
            value = state.query,
            onValueChange = actions::onQueryChange,
            placeholder = stringResource(R.string.recipes_search),
        )
    }
    spacedItem(key = "filters") { FilterRow(selected = state.filter, onSelect = actions::onFilterSelected) }
    spacedItem(key = "collections") { collections() }
    if (state.query.isBlank()) {
        spacedItem(key = "discover") { DiscoverButton(status = state.online, onDiscover = actions::onDiscover) }
        spacedItem(key = "import") { ImportLink(onImport = links.onImport) }
    }
    // A collection chosen keeps its dishes only.
    val found = collection?.let { ids -> state.found.filter { it.id in ids } } ?: state.found
    if (found.isEmpty()) {
        spacedItem(key = "empty") {
            Text(text = stringResource(R.string.recipes_empty), style = TiopTheme.type.body, color = TiopTheme.inkMuted)
        }
    }
    recipeRows(items = found, links = links)
    if (state.query.isNotBlank()) {
        onlineContent(
            state = state,
            actions = actions,
            onOpenRecipe = links.onOpenRecipe,
        )
    }
}

/** Draws « Découvrir », or what the discovery on the sources is doing once the user touched it. */
@Composable
private fun DiscoverButton(status: OnlineStatus?, onDiscover: () -> Unit) {
    when (status) {
        OnlineStatus.Searching -> OnlineLine(text = stringResource(R.string.recipes_online_searching))
        OnlineStatus.Offline -> Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            OnlineLine(text = stringResource(R.string.recipes_offline))
            TiopSecondaryButton(text = stringResource(R.string.recipes_discover), onClick = onDiscover)
        }
        else -> TiopSecondaryButton(text = stringResource(R.string.recipes_discover), onClick = onDiscover)
    }
}

/** Adds the search on the sources to the list: its button, what it is doing, or the recipes it found. */
private fun LazyListScope.onlineContent(
    state: RecipesUiState,
    actions: RecipesActions,
    onOpenRecipe: (String) -> Unit,
) {
    when (state.online) {
        null -> spacedItem(key = "online-search") {
            TiopSecondaryButton(
                text = stringResource(R.string.recipes_online_search, state.query.trim()),
                onClick = actions::onSearchOnline,
            )
        }
        OnlineStatus.Searching -> spacedItem(key = "online-searching") {
            OnlineLine(text = stringResource(R.string.recipes_online_searching))
        }
        OnlineStatus.Offline -> spacedItem(key = "online-offline") {
            OnlineLine(text = stringResource(R.string.recipes_offline))
        }
        OnlineStatus.Found -> spacedItem(key = "online-found") {
            OnlineCard(items = state.onlineItems, onOpenRecipe = onOpenRecipe)
        }
    }
}

/** Draws one quiet line about the sources on the internet. */
@Composable
private fun OnlineLine(text: String) {
    Text(text = text, style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
}

/** Draws the recipes the search on the sources found, or says it found none. */
@Composable
private fun OnlineCard(items: List<RecipeItem>, onOpenRecipe: (String) -> Unit) {
    if (items.isEmpty()) {
        OnlineLine(text = stringResource(R.string.recipes_online_none))
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            SectionTitle(
                title = stringResource(R.string.recipes_online_title),
                subtitle = stringResource(R.string.recipes_online_subtitle),
            )
            items.forEach { item -> RichRow(item = item, onOpen = { onOpenRecipe(item.id) }) }
        }
    }
}

// The filters offered as chips; the others come from « Tout voir » of « Pour toi ».
private val ChipFilters = listOf(RecipeFilter.All, RecipeFilter.Quick, RecipeFilter.Cameroonian, RecipeFilter.Sweet)

// The space between two rows of recipes.
private val RowGap = 10.dp

/** Draws the filter chips in one row that scrolls sideways, the [selected] one filled. */
@Composable
private fun FilterRow(selected: RecipeFilter, onSelect: (RecipeFilter) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
    ) {
        // The chips of the mockup, and the filter of a « Tout voir » when it is none of them.
        (ChipFilters + selected).distinct().forEach { filter ->
            TiopFilterChip(label = filterName(filter), selected = filter == selected, onClick = { onSelect(filter) })
        }
    }
}

/** Returns the label of the chip of [filter]. */
@Composable
private fun filterName(filter: RecipeFilter): String = stringResource(
    when (filter) {
        RecipeFilter.All -> R.string.recipes_filter_all
        RecipeFilter.Quick -> R.string.recipes_filter_quick
        RecipeFilter.Sweet -> R.string.recipes_filter_sweet
        RecipeFilter.Cameroonian -> R.string.recipes_filter_cameroonian
        RecipeFilter.Fridge -> R.string.recipes_filter_fridge
        RecipeFilter.Everyday -> R.string.recipes_filter_everyday
    },
)

/** Adds the [items] as rows, each an element of the list so that only the rows on screen are drawn. */
private fun LazyListScope.recipeRows(items: List<RecipeItem>, links: RecipesLinks) {
    itemsIndexed(items, key = { _, item -> "row-${item.id}" }, contentType = { _, _ -> "recipe-row" }) { index, item ->
        RichRow(
            item = item,
            onOpen = { links.onOpenRecipe(item.id) },
            modifier = Modifier.appear(index).padding(bottom = RowGap),
        )
    }
    item(key = "rows-end") { Spacer(modifier = Modifier.height(cardGap - RowGap)) }
}

/** Draws the dish [item] as a rich row: what the fridge has of it and what it brings; [onOpen] opens it. */
@Composable
private fun RichRow(item: RecipeItem, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    TiopRecipeRow(recipe = recipeDisplay(item), onOpen = onOpen, modifier = modifier) {
        FridgeBadge(item = item)
        HighlightBadge(item = item)
    }
}
