package com.tiop.core.engine.normalize

import com.tiop.core.engine.model.Recipe

/**
 * A recipe in Tiop's shape, with how it got there.
 *
 * @property recipe The recipe, its lines in grams per portion.
 * @property servingsAssumed Whether the source gave no servings, so 4 were assumed.
 * @property lines How each line was matched, in the order of the recipe.
 */
data class NormalizedRecipe(val recipe: Recipe, val servingsAssumed: Boolean, val lines: List<LineMatch>)
