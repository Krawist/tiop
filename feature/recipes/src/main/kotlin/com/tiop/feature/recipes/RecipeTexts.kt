package com.tiop.feature.recipes

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.RecipeDisplay

/** Returns what a card or a row shows of the dish [item]. */
@Composable
internal fun recipeDisplay(item: RecipeItem) = RecipeDisplay(
    title = item.name,
    photoUrl = item.photoUrl,
    meta = recipeMeta(item),
    cookDescription = stringResource(R.string.recipes_cook_dish, item.name),
)

/** Returns the line under a dish, such as « 20 min · TheMealDB »: its time and its source, each when known. */
@Composable
internal fun recipeMeta(item: RecipeItem): String {
    val minutes = item.minutes?.let { stringResource(R.string.recipes_minutes, it) }
    val source = item.source?.let { sourceName(it) }
    return when {
        minutes != null && source != null -> stringResource(R.string.recipes_meta, minutes, source)
        else -> minutes ?: source.orEmpty()
    }
}

/** Returns the name of the [source] of a recipe as the user reads it. */
@Composable
internal fun sourceName(source: String): String = when (source) {
    "themealdb" -> "TheMealDB"
    "wikibooks" -> "Wikibooks"
    "tiop" -> "Tiop"
    "user" -> stringResource(R.string.recipes_source_user)
    else -> source
}
