package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Nutrient
import javax.inject.Inject
import javax.inject.Singleton

private const val GRAMS_PER_TABLE_ROW = 100.0

// The food tables name a food first, then its form: « Haricot, niébé, sec, cru ». The first two parts name the food.
private const val NAME_PARTS = 2

/** Default implementation for [NutrientSources]. Public so that the app's Hilt modules can bind it. */
@Singleton
class NutrientSourcesImpl @Inject constructor() : NutrientSources {
    override fun topSources(
        nutrient: Nutrient,
        ingredients: Collection<Ingredient>,
        lines: Collection<DishIngredient>,
        count: Int,
    ): List<NutrientSource> {
        val usualGrams = usualGramsById(lines)
        return ingredients
            .mapNotNull { ingredient ->
                usualGrams[ingredient.id]?.let { sourceOf(nutrient = nutrient, ingredient = ingredient, grams = it) }
            }
            .filter { it.amount > 0 }
            .sortedByDescending { it.amount }
            .distinctBy { it.name.lowercase() }
            .take(count)
    }

    /**
     * Returns, for each ingredient of the [lines], the grams one portion of a dish usually holds: the middle of the
     * amounts the lines give. A spice then weighs a gram or two, a meat a hundred.
     */
    private fun usualGramsById(lines: Collection<DishIngredient>): Map<String, Double> = lines
        .mapNotNull { line ->
            line.ingredientId?.let { id -> line.gramsPerPortion?.takeIf { it > 0 }?.let { id to it } }
        }
        .groupBy(keySelector = { it.first }, valueTransform = { it.second })
        .mapValues { (_, grams) -> grams.sorted()[grams.size / 2] }

    /** Returns what [grams] of the [ingredient] bring of the [nutrient]; `null` when it is unknown. */
    private fun sourceOf(nutrient: Nutrient, ingredient: Ingredient, grams: Double): NutrientSource? =
        amountPerTableRow(nutrient = nutrient, ingredient = ingredient)?.let { perTableRow ->
            NutrientSource(
                name = foodName(ingredient.name),
                amount = perTableRow * grams / GRAMS_PER_TABLE_ROW,
            )
        }

    /**
     * Returns how much of the [nutrient] 100 g of the [ingredient] bring; `null` when it is unknown. The tables have
     * no added sugars: they are the sugars of the foods flagged as added sugar.
     */
    private fun amountPerTableRow(nutrient: Nutrient, ingredient: Ingredient): Double? =
        if (nutrient == Nutrient.AddedSugars) {
            ingredient.sugars?.takeIf { ingredient.addedSugar }
        } else {
            ingredient.nutrients[nutrient]
        }

    /** Returns the first parts of a food table [name], such as « Haricot, niébé » for « Haricot, niébé, sec, cru ». */
    private fun foodName(name: String): String =
        name.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(NAME_PARTS).joinToString(", ")
}
