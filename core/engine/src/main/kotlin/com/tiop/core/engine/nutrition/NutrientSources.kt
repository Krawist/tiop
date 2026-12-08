package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Nutrient

/** Finds the ingredients that bring the most of a nutrient. */
interface NutrientSources {
    /**
     * Reads the [ingredients] and the dish [lines] that use them, and returns the [count] ingredients that bring the
     * most of the [nutrient] in the portion the dishes usually put, the most first, as [NutrientSource]s. Variants of
     * one food, such as raw and cooked, count once.
     */
    fun topSources(
        nutrient: Nutrient,
        ingredients: Collection<Ingredient>,
        lines: Collection<DishIngredient>,
        count: Int,
    ): List<NutrientSource>
}
