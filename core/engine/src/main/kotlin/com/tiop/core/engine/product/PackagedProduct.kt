package com.tiop.core.engine.product

import com.tiop.core.engine.model.Nutrient

/**
 * A packaged product, as Open Food Facts or the user describes it.
 *
 * @property barcode Its barcode.
 * @property name Its name.
 * @property per100g What 100 g of it bring, in each nutrient's unit; a nutrient missing is unknown.
 * @property sugars Its sugars per 100 g, in grams; `null` when unknown.
 * @property addedSugars Its added sugars per 100 g, in grams, when the label tells them; `null` otherwise.
 * @property servingGrams The grams of one serving, as on the label; `null` when unknown.
 * @property categories Its categories as Open Food Facts tags them, such as « en:biscuits ».
 */
data class PackagedProduct(
    val barcode: String,
    val name: String,
    val per100g: Map<Nutrient, Double>,
    val sugars: Double?,
    val addedSugars: Double?,
    val servingGrams: Double?,
    val categories: List<String>,
)
