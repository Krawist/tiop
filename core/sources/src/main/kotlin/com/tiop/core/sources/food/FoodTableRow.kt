package com.tiop.core.sources.food

import kotlinx.serialization.Serializable

/**
 * One food of the composition table, per 100 g of edible part; every amount is `null` when the table leaves it blank.
 *
 * @property code Its code in the table, such as « 04_057 » for FAO or « 169251 » for USDA.
 * @property name Its name shown, in French when the table has one.
 * @property englishName Its English name.
 * @property category Name of its [com.tiop.core.engine.model.IngredientCategory].
 * @property edible Part of the food as bought that is eaten, from 0 to 1.
 * @property energyKcal Energy in kilocalories.
 * @property protein Protein in grams.
 * @property fat Fat in grams.
 * @property carbohydrates Available carbohydrates in grams.
 * @property fibre Fibre in grams.
 * @property calcium Calcium in milligrams.
 * @property iron Iron in milligrams.
 * @property potassium Potassium in milligrams.
 * @property vitaminC Vitamin C in milligrams.
 * @property salt Salt in grams, computed from sodium.
 * @property sugars Sugars in grams; FAO only gives them for the added sugars.
 * @property addedSugar Whether the food is itself an added sugar.
 * @property density Grams in one millilitre, from the weight of a cup; `null` when the table has none.
 * @property pieceGrams Weight of a medium piece in grams; `null` when the table has none.
 */
@Serializable
internal data class FoodTableRow(
    val code: String,
    val name: String,
    val englishName: String,
    val category: String,
    val edible: Double? = null,
    val energyKcal: Double? = null,
    val protein: Double? = null,
    val fat: Double? = null,
    val carbohydrates: Double? = null,
    val fibre: Double? = null,
    val calcium: Double? = null,
    val iron: Double? = null,
    val potassium: Double? = null,
    val vitaminC: Double? = null,
    val salt: Double? = null,
    val sugars: Double? = null,
    val addedSugar: Boolean = false,
    val density: Double? = null,
    val pieceGrams: Double? = null,
)
