package com.tiop.feature.history.scan

/**
 * What the user writes of a product Open Food Facts does not know, per 100 g as on its label, each as typed.
 *
 * @property name Its name.
 * @property energy Kilocalories.
 * @property protein Grams of protein.
 * @property carbohydrates Grams of carbohydrates.
 * @property fat Grams of fat.
 * @property sugars Grams of sugars.
 * @property salt Grams of salt.
 * @property servingGrams The grams of one serving.
 * @property sweet Whether it is a sweet product (biscuits, cakes, sodas), whose sugars are added.
 */
internal data class ProductForm(
    val name: String = "",
    val energy: String = "",
    val protein: String = "",
    val carbohydrates: String = "",
    val fat: String = "",
    val sugars: String = "",
    val salt: String = "",
    val servingGrams: String = "",
    val sweet: Boolean = false,
)
