package com.tiop.feature.recipes.detail

import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.normalize.ScaledLine

/**
 * A recipe as its page shows it.
 *
 * @property name The name of the dish.
 * @property minutes Its total time in minutes; `null` when unknown.
 * @property keepsDays How many days a leftover stays good.
 * @property photoUrl Its photo; `null` for none.
 * @property videoUrl Its video; `null` for none.
 * @property kept The groups of foods the user keeps out of their dishes, which this one respects, such as « Piment ».
 * @property people How many people the quantities are for.
 * @property lines The ingredient lines, for [people].
 * @property steps The steps, in order.
 * @property nutrition What one portion of the user brings.
 * @property origin Where the recipe comes from; `null` for a dish of the user without source.
 */
internal data class RecipeDetail(
    val name: String,
    val minutes: Int?,
    val keepsDays: Int,
    val photoUrl: String?,
    val videoUrl: String?,
    val kept: List<String>,
    val people: Int,
    val lines: List<ScaledLine>,
    val steps: List<String>,
    val nutrition: PortionNutrition,
    val origin: RecipeOrigin?,
)
