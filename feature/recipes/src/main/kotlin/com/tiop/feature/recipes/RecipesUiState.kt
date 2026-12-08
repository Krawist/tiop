package com.tiop.feature.recipes

/**
 * What « Recettes » shows.
 *
 * @property loading Whether the dishes are still being read.
 * @property tab The view shown.
 * @property pick The dish of « Sur un coup de tête »; `null` when there is no dish.
 * @property quick The dishes of « En moins de 20 minutes », at most four.
 * @property fromPantry The dishes of « Avec ce que tu as », at most four; empty when « Ton frigo » makes none.
 * @property news The recipes discovered on the sources that « Nouveautés » offers, at most four; empty for none.
 * @property query What the user searches in « Toutes les recettes », as typed.
 * @property filter The active filter chip.
 * @property sections The dishes found, by kind, the largest kind first.
 * @property online Where the search or the discovery on the sources stands; `null` when the user asked none.
 * @property onlineItems The recipes the search on the sources found.
 * @property opened The recipe « Découvrir » found, to open once; `null` when there is none to open.
 */
internal data class RecipesUiState(
    val loading: Boolean,
    val tab: RecipesTab,
    val pick: RecipeItem?,
    val quick: List<RecipeItem>,
    val fromPantry: List<RecipeItem>,
    val news: List<RecipeItem>,
    val query: String,
    val filter: RecipeFilter,
    val sections: List<RecipeSection>,
    val online: OnlineStatus?,
    val onlineItems: List<RecipeItem>,
    val opened: String?,
)
