package com.tiop.core.engine.merge

import com.tiop.core.engine.model.Recipe

/**
 * The recipes left once the duplicates are merged.
 *
 * @property recipes Every recipe, a merged one once, in the order they were given.
 * @property merges What was merged into what.
 */
data class MergedRecipes(val recipes: List<Recipe>, val merges: List<RecipeMerge>)
