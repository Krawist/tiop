package com.tiop.core.sources.catalogue

import kotlinx.serialization.Serializable

/**
 * One food of the alias table, as `catalogue/aliases.json` stores it.
 *
 * @property ingredientId The food, such as « fao-04_018 »; `null` for a line that brings no nutrient, as water.
 * @property names Its names in English, French and local languages, in lower case and singular.
 * @property density Grams in one millilitre; `null` to use water's.
 * @property pieceGrams Weight of one piece in grams; `null` when it is not counted by pieces.
 * @property canGrams Weight of one can in grams; `null` to use a standard can.
 */
@Serializable
internal data class AliasRow(
    val ingredientId: String?,
    val names: List<String>,
    val density: Double?,
    val pieceGrams: Double?,
    val canGrams: Double?,
)
