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

// The kinds the sources use, in lower case, and the text that names each.
private val CategoryNames = mapOf(
    "beef" to R.string.recipes_category_beef,
    "breakfast" to R.string.recipes_category_breakfast,
    "chicken" to R.string.recipes_category_chicken,
    "dessert" to R.string.recipes_category_dessert,
    "goat" to R.string.recipes_category_goat,
    "lamb" to R.string.recipes_category_lamb,
    "miscellaneous" to R.string.recipes_category_miscellaneous,
    "pasta" to R.string.recipes_category_pasta,
    "pork" to R.string.recipes_category_pork,
    "seafood" to R.string.recipes_category_seafood,
    "side" to R.string.recipes_category_side,
    "starter" to R.string.recipes_category_starter,
    "vegan" to R.string.recipes_category_vegan,
    "vegetarian" to R.string.recipes_category_vegetarian,
)

/** Returns the name of a kind of dish as the user reads it; the kinds no text names keep the source's name. */
@Composable
internal fun categoryName(category: String?): String = when (category) {
    null -> stringResource(R.string.recipes_category_other)
    else -> CategoryNames[category.lowercase()]?.let { stringResource(it) } ?: category
}
