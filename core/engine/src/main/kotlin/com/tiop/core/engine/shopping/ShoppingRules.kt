package com.tiop.core.engine.shopping

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.Recipe

/** What to buy for the dishes to cook, and where. */
interface ShoppingRules {
    /**
     * Reads the [recipes] to cook, each with the portions it is cooked for, and returns the foods to buy: the grams of
     * each food summed over the dishes, without the foods the fridge holds ([inFridge]) nor those that weigh nothing
     * in a recipe (water, spices), the market first, then by name. The names and pieces come from [ingredients].
     */
    fun needsOf(
        recipes: Collection<Pair<Recipe, Double>>,
        ingredients: Map<String, Ingredient>,
        inFridge: Set<String>,
    ): List<ShoppingNeed>

    /** Returns where a food of the [category] is bought. */
    fun shopOf(category: IngredientCategory): Shop
}
