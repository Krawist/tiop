package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.NutritionFacts

/** What dishes and days bring, computed from the ingredients. */
interface DishNutrition {
    /**
     * Reads the ingredient [lines] of a dish, in grams per portion, and the [ingredients] they name, and creates the
     * [NutritionFacts] of [portions] portions. A nutrient an ingredient lacks, or any nutrient when a line is not
     * matched or has no quantity, is unknown. Returns `null` for a dish without lines: its nutrition is unknown.
     */
    fun factsOf(
        lines: Collection<DishIngredient>,
        ingredients: Map<String, Ingredient>,
        portions: Double,
    ): NutritionFacts?

    /** Adds up the [facts] of the meals of a day; a nutrient unknown in one meal is unknown for the day. */
    fun sum(facts: Collection<NutritionFacts>): NutritionFacts?
}
