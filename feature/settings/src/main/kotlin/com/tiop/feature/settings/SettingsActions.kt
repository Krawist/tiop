package com.tiop.feature.settings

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

    /** Saves the [style] the user chose; every screen follows at once. */
    fun onStyleSelected(style: TiopStyle)
}
