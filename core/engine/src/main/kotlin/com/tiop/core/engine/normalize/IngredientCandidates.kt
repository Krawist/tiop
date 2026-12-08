package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Ingredient

/** Finds the foods of the composition table a recipe line may name, for the model to choose among. */
interface IngredientCandidates {
    /**
     * Reads the ingredient [name] of a recipe line, such as « smoked mackerel », and returns at most [limit]
     * [Ingredient]s that share words with it, those sharing the most first.
     */
    fun find(name: String, ingredients: Collection<Ingredient>, limit: Int): List<Ingredient>
}
