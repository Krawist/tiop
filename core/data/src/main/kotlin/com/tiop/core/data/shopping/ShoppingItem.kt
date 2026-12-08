package com.tiop.core.data.shopping

import com.tiop.core.engine.shopping.Shop

/**
 * An item of the shopping list.
 *
 * @property key What tells it apart: the ID of its food, or « custom- » and an ID for an item added by hand.
 * @property ingredientId Its food; `null` for an item added by hand that Tiop did not recognise.
 * @property name Its name.
 * @property grams How much the dishes need, in grams; `null` for an item added by hand.
 * @property pieces How many pieces, such as 3 tomatoes; `null` for a food sold by weight.
 * @property quantity How much, as the user wrote it, for an item added by hand; `null` otherwise.
 * @property shop Where it is bought.
 * @property priceFcfa What it costs, in CFA francs; `null` when unknown.
 * @property ticked Whether it is bought.
 * @property custom Whether the user added it by hand.
 */
data class ShoppingItem(
    val key: String,
    val ingredientId: String?,
    val name: String,
    val grams: Double?,
    val pieces: Int?,
    val quantity: String?,
    val shop: Shop,
    val priceFcfa: Int?,
    val ticked: Boolean,
    val custom: Boolean,
)
