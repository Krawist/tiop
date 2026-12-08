package com.tiop.core.data.food

/** Fills the ingredients from the food composition table shipped with the app. */
interface FoodTableImporter {
    /**
     * Imports the table when it was never imported or the app ships a newer version, updating the ingredients in
     * place so the dishes that use them stay linked. Returns whether it imported.
     */
    suspend fun importIfNeeded(): Boolean
}
