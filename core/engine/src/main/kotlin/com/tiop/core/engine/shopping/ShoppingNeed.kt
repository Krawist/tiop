package com.tiop.core.engine.shopping

/**
 * A food to buy for the dishes of the plan.
 *
 * @property ingredientId The food.
 * @property name Its name, as the shop calls it.
 * @property grams How much the dishes need, in grams.
 * @property pieces How many pieces that makes, such as 3 tomatoes; `null` for a food sold by weight.
 * @property shop Where it is bought.
 */
data class ShoppingNeed(
    val ingredientId: String,
    val name: String,
    val grams: Double,
    val pieces: Int?,
    val shop: Shop,
)
