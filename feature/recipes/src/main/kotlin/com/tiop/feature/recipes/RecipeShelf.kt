package com.tiop.feature.recipes

/**
 * One section of « Pour toi » with its recipes.
 *
 * @property shelf Which section it is.
 * @property items Its recipes, in the order they show; never empty.
 */
internal data class RecipeShelf(val shelf: Shelf, val items: List<RecipeItem>)
