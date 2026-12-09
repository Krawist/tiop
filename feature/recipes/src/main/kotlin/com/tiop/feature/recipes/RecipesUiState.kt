package com.tiop.feature.recipes

/**
 * What « Recettes » shows.
 *
 * @property loading Whether the dishes are still being read.
 * @property tab The view shown.
 * @property pick The dish of « Sur un coup de tête »; `null` when there is no dish.
 * @property thinking Whether Tiop is thinking of another dish for « Surprends-moi ».
 * @property shelves The sections of « Pour toi » that hold recipes, in their order.
 * @property fridgeEmpty Whether « Ton frigo » is empty, so that « Pour toi » invites the user to fill it.
 * @property query What the user searches in « Toutes les recettes », as typed.
 * @property filter The active filter chip.
 * @property found The dishes found, by name.
 * @property online Where the search or the discovery on the sources stands; `null` when the user asked none.
 * @property onlineItems The recipes the search on the sources found.
 * @property opened The recipe « Découvrir » found, to open once; `null` when there is none to open.
 */
internal data class RecipesUiState(
    val loading: Boolean,
    val tab: RecipesTab,
    val pick: RecipeItem?,
    val thinking: Boolean,
    val shelves: List<RecipeShelf>,
    val fridgeEmpty: Boolean,
    val query: String,
    val filter: RecipeFilter,
    val found: List<RecipeItem>,
    val online: OnlineStatus?,
    val onlineItems: List<RecipeItem>,
    val opened: String?,
)
