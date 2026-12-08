package com.tiop.core.data.adapt

import com.tiop.core.engine.model.Recipe

/** Rewrites a recipe for a wish of the user, with a model. */
interface RecipeAdapter {
    /** Returns whether recipes can be adapted: a Claude key is saved. */
    suspend fun canAdapt(): Boolean

    /**
     * Rewrites the [recipe] for the [wish], such as « sans piment », keeping out the foods of [keptOut] and using, when
     * the wish asks for it, the foods of [fridge]. Returns the new recipe, as [externalId], or `null` when the model
     * cannot.
     */
    suspend fun adapt(
        recipe: Recipe,
        wish: String,
        keptOut: Collection<String>,
        fridge: Collection<String>,
        externalId: String,
    ): AdaptedRecipe?
}
