package com.tiop.core.data.translate

import com.tiop.core.engine.model.Recipe

/** Translates the recipes found, imported or adapted on the phone into French and English. */
interface RecipeTranslator {
    /**
     * Returns the [recipe] with its texts in French and English, but the language it is written in, which it then
     * knows; the [recipe] as it is when it already has a text, without a Claude key, or when the model cannot answer.
     */
    suspend fun translated(recipe: Recipe): Recipe
}
