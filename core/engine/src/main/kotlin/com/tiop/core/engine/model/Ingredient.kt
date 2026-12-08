package com.tiop.core.engine.model

/**
 * An ingredient and what 100 g of its edible part contain.
 *
 * @property id Stable identifier, such as « fao-02_001 ».
 * @property name Name shown to the user.
 * @property category Family of the ingredient.
 * @property nutrients Amount of each nutrient in 100 g, in the nutrient's unit; a nutrient missing from the map is
 *   unknown, never zero. Added sugars are never in it: they come from [sugars] and [addedSugar].
 * @property sugars Sugars in 100 g, in grams; `null` when unknown.
 * @property addedSugar Whether the ingredient is itself an added sugar (sugar, honey, syrup, sweetened condensed milk):
 *   its sugars then count as added sugars.
 * @property densityGramsPerMl Grams in one millilitre, to convert volumes; `null` to use water's.
 * @property pieceGrams Average weight of one piece in grams, such as one onion; `null` when it is not counted by
 *   pieces.
 * @property source Where its data comes from.
 * @property sourceCode Its code in the source, such as the FAO code or the barcode; `null` for a manual one.
 */
data class Ingredient(
    val id: String,
    val name: String,
    val category: IngredientCategory,
    val nutrients: Map<Nutrient, Double>,
    val sugars: Double?,
    val addedSugar: Boolean,
    val densityGramsPerMl: Double?,
    val pieceGrams: Double?,
    val source: IngredientSource,
    val sourceCode: String?,
)
