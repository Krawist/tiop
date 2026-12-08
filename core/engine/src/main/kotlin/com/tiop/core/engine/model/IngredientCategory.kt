package com.tiop.core.engine.model

/**
 * The family of an ingredient, from the groups of the food composition table. The balance of the week is judged from
 * it: a dish counts as green or as protein from its ingredients, never from its name.
 */
enum class IngredientCategory {
    /** Green leaves, such as ndolé, folong, eru or spinach. */
    LeafyGreen,

    /** Other vegetables, such as tomato, onion or okra. */
    Vegetable,
    Fruit,

    /** Grains, tubers and plantain, such as rice, cassava or yam. */
    Starch,

    /** Beans, peas and groundnuts. */
    Legume,
    Meat,
    Fish,
    Egg,
    Dairy,

    /** Oils and fats, such as palm oil. */
    Fat,

    /** Sugar, honey, syrups and sweets. */
    Sweet,

    /** Spices, stock cubes and sauces. */
    Condiment,
    Drink,
    Other,
}
