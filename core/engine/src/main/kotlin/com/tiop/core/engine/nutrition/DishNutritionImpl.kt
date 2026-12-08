package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutritionFacts
import javax.inject.Inject
import javax.inject.Singleton

// The table gives amounts for 100 g of edible part.
private const val TABLE_GRAMS = 100.0

/** Default implementation for [DishNutrition]. Public so that the app's Hilt modules can bind it. */
@Singleton
class DishNutritionImpl @Inject constructor() : DishNutrition {
    override fun factsOf(
        lines: Collection<DishIngredient>,
        ingredients: Map<String, Ingredient>,
        portions: Double,
    ): NutritionFacts? = lines.takeIf { it.isNotEmpty() }?.let {
        NutritionFacts(
            Nutrient.entries.associateWith { nutrient ->
                lines.map { line ->
                    lineAmount(line = line, ingredient = line.ingredientId?.let(ingredients::get), nutrient = nutrient)
                }
                    .sumKnown()
                    ?.times(portions)
            },
        )
    }

    /**
     * Returns the amount of [nutrient] that one portion of the [line] brings, or `null` when it cannot be known: the
     * line is not matched, has no quantity, or its [ingredient] lacks the nutrient. A line of 0 g, such as water,
     * brings nothing, matched or not.
     */
    private fun lineAmount(line: DishIngredient, ingredient: Ingredient?, nutrient: Nutrient): Double? {
        val grams = line.gramsPerPortion
        val per100 = ingredient?.let { perHundredGrams(it, nutrient) }
        return when {
            grams == 0.0 -> 0.0
            grams != null && per100 != null -> per100 * grams / TABLE_GRAMS
            else -> null
        }
    }

    override fun sum(facts: Collection<NutritionFacts>): NutritionFacts? = facts.takeIf { it.isNotEmpty() }?.let {
        NutritionFacts(Nutrient.entries.associateWith { nutrient -> facts.map { it.amounts[nutrient] }.sumKnown() })
    }
}

/**
 * Returns what 100 g of [ingredient] contain of [nutrient]. Added sugars are the sugars of an ingredient that is itself
 * an added sugar, and none for the others.
 */
private fun perHundredGrams(ingredient: Ingredient, nutrient: Nutrient): Double? =
    if (nutrient == Nutrient.AddedSugars) {
        if (ingredient.addedSugar) ingredient.sugars else 0.0
    } else {
        ingredient.nutrients[nutrient]
    }

/** Returns the sum of these amounts, or `null` when one of them is unknown. */
private fun Collection<Double?>.sumKnown(): Double? = if (any { it == null }) null else filterNotNull().sum()
