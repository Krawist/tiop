package com.tiop.core.engine.week

import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.Ingredient

/** Tells what a dish brings to the balance of the week, from the categories of its ingredients, never from its name. */
interface BalanceRules {
    /** Reads the [lines] of a dish, matched to the [ingredients], and creates its [MealBalance]. */
    fun balanceOf(lines: Collection<DishIngredient>, ingredients: Map<String, Ingredient>): MealBalance
}
