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
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme

/** Adds « Toutes les recettes » to the list: the search, the filter chips, then the dishes found by kind. */
internal fun LazyListScope.allRecipesContent(
    state: RecipesUiState,
    actions: RecipesActions,
    onOpenRecipe: (String) -> Unit,
    onCook: (String) -> Unit,
) {
    item(key = "search") {
        TiopSearchField(
            value = state.query,
            onValueChange = actions::onQueryChange,
            placeholder = stringResource(R.string.recipes_search),
        )
    }
    item(key = "filters") { FilterRow(selected = state.filter, onSelect = actions::onFilterSelected) }
    if (state.sections.isEmpty()) {
        item(key = "empty") {
            Text(text = stringResource(R.string.recipes_empty), style = TiopTheme.type.body, color = TiopTheme.inkMuted)
        }
    }
    state.sections.forEach { section ->
        item(key = "section-${section.category}") {
            SectionCard(section = section, onOpenRecipe = onOpenRecipe, onCook = onCook)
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
                    title = item.name,
                    meta = recipeMeta(item),
                    cookDescription = stringResource(R.string.recipes_cook_dish, item.name),
                    onOpen = { onOpenRecipe(item.id) },
                    onCook = { onCook(item.id) },
                    last = index == section.items.lastIndex,
                )
            }
        }
    }
}
