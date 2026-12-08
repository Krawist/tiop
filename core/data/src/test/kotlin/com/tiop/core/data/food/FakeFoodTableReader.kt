package com.tiop.core.data.food

/** A [FoodTableReader] that reads the FAO table of version 1 holding the [foods], each written as JSON. */
internal class FakeFoodTableReader(private vararg val foods: String) : FoodTableReader {
    override suspend fun read() =
        listOf("""{"version":1,"id":"fao","source":"my-source","foods":[${foods.joinToString(",")}]}""")
}
