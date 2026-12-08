package com.tiop.feature.recipes.collections

import com.tiop.core.engine.model.RecipeCollection

/**
 * The collections of recipes as « Recettes » shows them.
 *
 * @property collections Every collection, by name.
 * @property selected The collection chosen as a filter; `null` when none is.
 */
internal data class CollectionsUiState(val collections: List<RecipeCollection>, val selected: RecipeCollection?)
