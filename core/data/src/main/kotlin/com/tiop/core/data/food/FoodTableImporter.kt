package com.tiop.core.data.food

/** Fills the ingredients from the food composition tables shipped with the app. */
interface FoodTableImporter {
    /**
     * Imports each table that was never imported or that the app ships in a newer version, updating the ingredients
     * in place so the dishes that use them stay linked. Returns whether it imported any.
     */
    suspend fun importIfNeeded(): Boolean
}
