package com.tiop.core.engine.pantry

import com.tiop.core.engine.model.DishSummary
import com.tiop.core.engine.model.IngredientCategory

/** The rules of « Ton frigo »: how foods are grouped and which dishes they make. */
interface PantryRules {
    /** Returns the group of « Ton frigo » a food of the [category] shows in. */
    fun groupOf(category: IngredientCategory): PantryGroup

    /**
     * Reads the [dishes] and the [categories] of their ingredients, and returns up to [count] dishes whose main
     * ingredients are mostly [present], the most complete first. Spices, oil, sugar, drinks and water do not count:
     * every kitchen has them.
     */
    fun cookable(
        dishes: Collection<DishSummary>,
        present: Set<String>,
        categories: Map<String, IngredientCategory>,
        count: Int,
    ): List<DishSummary>

    /**
     * Reads the [dish] and the [categories] of its ingredients, and returns how many of its main ingredients are not
     * [present]; staples and water do not count.
     */
    fun missingCount(dish: DishSummary, present: Set<String>, categories: Map<String, IngredientCategory>): Int
}
