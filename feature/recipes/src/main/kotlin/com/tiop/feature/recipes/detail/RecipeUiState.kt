package com.tiop.feature.recipes.detail

/** What the recipe page shows. */
internal sealed interface RecipeUiState {
    /**
     * The recipe.
     *
     * @property detail The recipe as the page shows it.
     */
    data class Shown(val detail: RecipeDetail) : RecipeUiState

    /** The dish is no longer in the catalogue, such as one the user removed meanwhile. */
    data object Missing : RecipeUiState
}
