package com.tiop.feature.recipes

/**
 * The dishes of one kind in « Toutes les recettes ».
 *
 * @property category Their kind as the source names it, such as « Dessert »; `null` for the dishes of no known kind.
 * @property items The dishes, by name.
 */
internal data class RecipeSection(val category: String?, val items: List<RecipeItem>)
