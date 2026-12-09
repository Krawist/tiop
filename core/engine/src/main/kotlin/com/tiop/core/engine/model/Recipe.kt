package com.tiop.core.engine.model

import kotlinx.serialization.Serializable

/**
 * A dish with everything needed to cook it and credit it.
 *
 * @property dish The dish.
 * @property ingredients Its ingredient lines, in the order of the recipe.
 * @property steps Its steps, in order.
 * @property origins Where it comes from; the first is its primary origin, the others were merged into it.
 * @property texts The recipe in other languages than the [Dish.language] it is written in; empty when it has none.
 */
@Serializable
data class Recipe(
    val dish: Dish,
    val ingredients: List<DishIngredient>,
    val steps: List<DishStep>,
    val origins: List<RecipeOrigin>,
    val texts: List<RecipeText> = emptyList(),
)
