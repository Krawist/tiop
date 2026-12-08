package com.tiop.core.sources.food

/** Reads the food composition table that the app ships and the catalogue tool uses. */
interface FoodTableParser {
    /** Reads the JSON [text] of the table and creates its [FoodTable]. */
    fun parse(text: String): FoodTable
}
