package com.tiop.feature.history.logmeal

/** What the user does in « Où ? », for a bought meal. */
internal interface MealPlaceActions {
    /** Reads where the phone is, offers the places nearby and picks the one the user stands at. */
    fun onLocate()

    /** Picks the place [placeId] the meal comes from; `null` for a new place. */
    fun onPlaceChosen(placeId: String?)

    /** Keeps the name of the new place as the user types it. */
    fun onPlaceNameChange(text: String)
}
