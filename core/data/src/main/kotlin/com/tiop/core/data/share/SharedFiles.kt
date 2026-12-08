package com.tiop.core.data.share

import com.tiop.core.sources.share.SharedBundle

/** Makes the Tiop files the user sends a friend, and imports those a friend sent. */
interface SharedFiles {
    /** Returns the text of the Tiop file of the recipe of the dish [dishId]; `null` when there is no such dish. */
    suspend fun ofRecipe(dishId: String): String?

    /** Returns the text of the Tiop file of the collection [collectionId] with its recipes; `null` for none. */
    suspend fun ofCollection(collectionId: String): String?

    /** Returns the text of the Tiop file of the places of « Carte ». */
    suspend fun ofPlaces(): String

    /** Reads the [text] of a Tiop file; `null` when it is not one. */
    fun read(text: String): SharedBundle?

    /**
     * Imports from the [bundle] the recipes of the dishes [dishIds] the phone does not have yet, the collections of
     * [collections] (by name, with their dishes the phone has) and the places of [places] (by name, as « À essayer »);
     * returns how many things were added.
     */
    suspend fun import(bundle: SharedBundle, dishIds: Set<String>, collections: Set<String>, places: Set<String>): Int
}
