package com.tiop.feature.settings

import com.tiop.core.ai.KeyCheck
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.TiopStyle

/** What the user can change on « Réglages ». */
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

    /** Saves the Claude model the user wrote; returns `false` for an empty one. */
    fun saveClaudeModel(text: String): Boolean

    /** Saves the Gemini key the user pasted when it looks like one. */
    suspend fun saveGeminiKey(text: String): KeyCheck

    /** Saves the [style] the user chose; every screen follows at once. */
    fun onStyleSelected(style: TiopStyle)
}
