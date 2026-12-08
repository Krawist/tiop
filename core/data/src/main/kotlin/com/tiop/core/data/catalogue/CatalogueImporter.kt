package com.tiop.core.data.catalogue

/** Fills the dishes from the base catalogue shipped with the app. */
interface CatalogueImporter {
    /**
     * Imports the catalogue when it was never imported or the app ships a newer version: adds and corrects its
     * recipes, but never overwrites a dish the user edited nor brings back one the user removed. Returns whether it
     * imported.
     */
    suspend fun importIfNeeded(): Boolean
}
