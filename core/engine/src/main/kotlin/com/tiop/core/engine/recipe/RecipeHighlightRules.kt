package com.tiop.core.engine.recipe

import com.tiop.core.engine.nutrition.PortionNutrition
import com.tiop.core.engine.week.MealBalance

/** Chooses what a recipe card says of the recipe. */
interface RecipeHighlightRules {
    /**
     * Reads the [nutrition] of one portion of the user, the [balance] of the recipe and its time in [minutes] (`null`
     * when unknown), and returns what stands out most; `null` when nothing does.
     */
    fun highlightOf(nutrition: PortionNutrition, balance: MealBalance, minutes: Int?): RecipeHighlight?
}
