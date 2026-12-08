package com.tiop.feature.recipes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.component.TiopRecipeRow
import com.tiop.core.design.component.TiopSearchField
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.recipes.importing.ImportLink

/**
 * Adds « Toutes les recettes » to the list: the search, the filter chips, then the dishes found by kind. Without a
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
    item(key = "search") {
        TiopSearchField(
            value = state.query,
            onValueChange = actions::onQueryChange,
            placeholder = stringResource(R.string.recipes_search),
        )
    }
    item(key = "filters") { FilterRow(selected = state.filter, onSelect = actions::onFilterSelected) }
    item(key = "collections") { collections() }
    if (state.query.isBlank()) {
        item(key = "discover") { DiscoverButton(status = state.online, onDiscover = actions::onDiscover) }
        item(key = "import") { ImportLink(onImport = links.onImport) }
    }
    if (state.sections.isEmpty()) {
        item(key = "empty") {
            Text(text = stringResource(R.string.recipes_empty), style = TiopTheme.type.body, color = TiopTheme.inkMuted)
        }
    }
    // A collection chosen keeps its dishes only.
    val sections = collection?.let { ids ->
        state.sections.map {
            it.copy(items = it.items.filter { item -> item.id in ids })
        }.filter { it.items.isNotEmpty() }
    } ?: state.sections
    sections.forEach { section ->
        item(key = "section-${section.category}") {
            SectionCard(section = section, onOpenRecipe = links.onOpenRecipe, onCook = links.onCook)
        }
    }
    if (state.query.isNotBlank()) {
        onlineContent(
            state = state,
            actions = actions,
            onOpenRecipe = links.onOpenRecipe,
            onCook = links.onCook,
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
    onCook: (String) -> Unit,
) {
    when (state.online) {
        null -> item(key = "online-search") {
            TiopSecondaryButton(
                text = stringResource(R.string.recipes_online_search, state.query.trim()),
                onClick = actions::onSearchOnline,
            )
        }
        OnlineStatus.Searching -> item(key = "online-searching") {
            OnlineLine(text = stringResource(R.string.recipes_online_searching))
        }
        OnlineStatus.Offline -> item(key = "online-offline") {
            OnlineLine(text = stringResource(R.string.recipes_offline))
        }
        OnlineStatus.Found -> item(key = "online-found") {
            OnlineCard(items = state.onlineItems, onOpenRecipe = onOpenRecipe, onCook = onCook)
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
private fun OnlineCard(items: List<RecipeItem>, onOpenRecipe: (String) -> Unit, onCook: (String) -> Unit) {
    if (items.isEmpty()) {
        OnlineLine(text = stringResource(R.string.recipes_online_none))
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
            SectionTitle(
                title = stringResource(R.string.recipes_online_title),
                subtitle = stringResource(R.string.recipes_online_subtitle),
            )
            TiopCard {
                items.forEachIndexed { index, item ->
                    TiopRecipeRow(
                        recipe = recipeDisplay(item),
                        onOpen = { onOpenRecipe(item.id) },
                        onCook = { onCook(item.id) },
                        last = index == items.lastIndex,
                    )
                }
            }
        }
    }
}

/** Draws the filter chips in one row that scrolls sideways, the [selected] one filled. */
@Composable
private fun FilterRow(selected: RecipeFilter, onSelect: (RecipeFilter) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
    ) {
        RecipeFilter.entries.forEach { filter ->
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
    },
)

/** Draws the name of a kind of dish with its count, then its dishes in one card. */
@Composable
private fun SectionCard(section: RecipeSection, onOpenRecipe: (String) -> Unit, onCook: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = categoryName(section.category), style = TiopTheme.type.label, color = TiopTheme.inkMuted)
            Text(text = section.items.size.toString(), style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
        }
        TiopCard {
            section.items.forEachIndexed { index, item ->
                TiopRecipeRow(
                    recipe = recipeDisplay(item),
                    onOpen = { onOpenRecipe(item.id) },
                    onCook = { onCook(item.id) },
                    last = index == section.items.lastIndex,
                )
            }
        }
    }
}
