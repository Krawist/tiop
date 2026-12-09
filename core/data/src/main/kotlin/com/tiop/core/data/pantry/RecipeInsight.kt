package com.tiop.core.data.pantry

import com.tiop.core.engine.recipe.RecipeHighlight

/**
 * What a recipe card says of a recipe for the user.
 *
 * @property missing How many of its main ingredients are not in « Ton frigo »; `null` while the fridge is empty.
 * @property highlight What stands out in one portion of the user; `null` when nothing does.
 */
data class RecipeInsight(val missing: Int?, val highlight: RecipeHighlight?)
