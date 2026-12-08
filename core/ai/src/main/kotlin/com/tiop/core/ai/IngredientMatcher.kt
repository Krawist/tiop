package com.tiop.core.ai

import com.tiop.core.engine.model.Ingredient

/** Asks the model which food of the composition table a recipe line names, when no alias knows it. */
interface IngredientMatcher {
    /**
     * Sends the recipe [line] and its [candidates] to Claude and returns the ID of the [Ingredient] it chose, or `null`
     * when none fits, when no key is saved or when Claude cannot be reached.
     */
    suspend fun pick(line: String, candidates: List<Ingredient>): String?
}
