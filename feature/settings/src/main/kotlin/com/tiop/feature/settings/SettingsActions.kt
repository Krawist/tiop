package com.tiop.feature.settings

import com.tiop.core.ai.KeyCheck
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Preparation
import com.tiop.core.engine.model.TiopStyle

/** What the user can change on « Réglages ». */
// One action per setting of the screen: the count grows with its sections.
@Suppress("TooManyFunctions")
internal interface SettingsActions {
    /** Saves the first name the user wrote; an empty one is kept as none. */
    fun saveFirstName(text: String): Boolean

    /** Saves how many meals the user eats a day. */
    fun onMealsPerDaySelected(mealsPerDay: Int)

    /** Saves how many people the user cooks for; returns `false`, saving nothing, when it is not a valid number. */
    fun saveHouseholdSize(text: String): Boolean

    /** Saves the cooking the user eats most. */
    fun onBaseCuisineSelected(cuisine: Cuisine)

    /** Checks the Claude key the user pasted and saves it once Anthropic accepts it. */
    suspend fun saveClaudeKey(text: String): KeyCheck

    /** Forgets the Claude key. */
    fun clearClaudeKey()

    /** Saves the Claude [model] the user chose. */
    fun onClaudeModelSelected(model: String)

    /** Saves the Gemini key the user pasted when it looks like one. */
    suspend fun saveGeminiKey(text: String): KeyCheck

    /** Forgets the Gemini key. */
    fun clearGeminiKey()

    /** Returns at most a few ingredients whose name contains [text], to keep one out of the dishes. */
    suspend fun searchIngredients(text: String): List<Ingredient>

    /** Keeps the ingredient [ingredientId] out of the dishes, only in [preparation], or in every form when `null`. */
    fun addExclusion(ingredientId: String, preparation: Preparation?)

    /** Lets the food of [exclusion] back into the dishes. */
    fun removeExclusion(exclusion: Exclusion)

    /** Saves the [style] the user chose; every screen follows at once. */
    fun onStyleSelected(style: TiopStyle)
}
