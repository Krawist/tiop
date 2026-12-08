package com.tiop.core.data.food

/** Reads the food composition table shipped with the app. */
internal interface FoodTableReader {
    /** Returns the JSON text of the table. */
    suspend fun read(): String
}
