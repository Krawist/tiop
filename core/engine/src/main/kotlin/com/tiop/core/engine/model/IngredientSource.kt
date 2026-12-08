package com.tiop.core.engine.model

/** Where the data of an ingredient comes from. */
enum class IngredientSource {
    /** The FAO/INFOODS food composition table for Western Africa. */
    Fao,

    /** Open Food Facts, from a barcode. */
    OpenFoodFacts,

    /** Typed by the user. */
    Manual,
}
