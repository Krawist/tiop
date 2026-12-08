package com.tiop.core.data.adapt

/** Adapts a recipe of the catalogue for a wish of the user. */
interface RecipeAdaptation {
    /**
     * Rewrites the recipe of the dish [dishId] for the [wish], with the user's exclusions and fridge, and keeps the
     * new recipe aside, normalized, until the user keeps it.
     */
    suspend fun propose(dishId: String, wish: String): AdaptOutcome
}
