package com.tiop.core.engine.normalize

/**
 * Names a recipe may use for one ingredient, with what converts its quantities to grams.
 *
 * @property ingredientId The ingredient named; `null` for a line that brings no nutrient, such as water.
 * @property names Its names in English, French and local languages, in lower case and singular.
 * @property densityGramsPerMl Grams in one millilitre, to convert a volume; `null` to use water's.
 * @property pieceGrams Weight of one piece in grams, such as one onion; `null` when it is not counted by pieces.
 * @property canGrams Weight of one can in grams; `null` to use a standard can of 400 g.
 */
data class AliasEntry(
    val ingredientId: String?,
    val names: List<String>,
    val densityGramsPerMl: Double?,
    val pieceGrams: Double?,
    val canGrams: Double?,
)
