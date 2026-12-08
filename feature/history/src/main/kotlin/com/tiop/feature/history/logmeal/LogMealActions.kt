package com.tiop.feature.history.logmeal

import com.tiop.core.engine.meal.PortionSize

/** What the user does on « Enregistrer un repas ». */
internal interface LogMealActions {
    /** Says the meal is the dish [choice]. */
    fun onChoose(choice: DishChoice)

    /** Opens or closes the search of « Autre chose… ». */
    fun onSearching(open: Boolean)

    /** Keeps what the user searches, as typed. */
    fun onQueryChange(text: String)

    /** Creates a dish named as searched and says the meal is that dish. */
    fun onCreateDish()

    /** Keeps the [size] of the portion. */
    fun onSizeSelected(size: PortionSize)

    /** Keeps whether the meal was [bought]. */
    fun onBoughtSelected(bought: Boolean)

    /** Keeps the price typed. */
    fun onPriceChange(text: String)

    /** Records the meal. */
    fun onSave()

    /** Looks at the [photo] (a JPEG) of the plate to guess the dish, and keeps it with the meal. */
    fun onPhoto(photo: ByteArray)
}
