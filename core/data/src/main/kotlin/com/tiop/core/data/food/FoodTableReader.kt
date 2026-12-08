package com.tiop.core.data.food

/** Reads the food composition tables shipped with the app. */
internal interface FoodTableReader {
    /** Returns the JSON text of each table. */
    suspend fun read(): List<String>
}
