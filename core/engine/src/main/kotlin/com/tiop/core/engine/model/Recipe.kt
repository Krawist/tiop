package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * A dish with everything needed to cook it and credit it.
 *
 * @property dish The dish.
 * @property ingredients Its ingredient lines, in the order of the recipe.
 * @property steps Its steps, in order.
 * @property origins Where it comes from; the first is its primary origin, the others were merged into it.
 */
@Serializable
data class Recipe(
    val dish: Dish,
    val ingredients: List<DishIngredient>,
    val steps: List<DishStep>,
    val origins: List<RecipeOrigin>,
)
