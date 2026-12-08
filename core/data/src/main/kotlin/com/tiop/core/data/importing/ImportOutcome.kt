package com.tiop.core.data.importing

/** How an import ended. */
sealed interface ImportOutcome {
    /**
     * The recipe is a recipe of the user.
     *
     * @property dishId Its dish.
     */
    data class Imported(val dishId: String) : ImportOutcome

    /** The page, the video or the photo holds no recipe. */
    data object NotARecipe : ImportOutcome

    /**
     * Reading it needs a key the user has not saved.
     *
     * @property provider The provider of that key.
     */
    data class NeedsKey(val provider: AiProvider) : ImportOutcome

    /** The page or the provider cannot be reached. */
    data object Unreachable : ImportOutcome
}
