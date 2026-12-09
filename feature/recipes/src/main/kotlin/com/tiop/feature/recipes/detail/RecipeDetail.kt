package com.tiop.feature.recipes.detail

import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.PhotoCredit
import com.tiop.core.engine.model.RecipeOrigin
import com.tiop.core.engine.normalize.ScaledLine
import com.tiop.core.engine.nutrition.PortionNutrition

/**
 * A recipe as its page shows it.
 *
 * @property name The name of the dish.
 * @property minutes Its total time in minutes; `null` when unknown.
 * @property keepsDays How many days a leftover stays good.
 * @property photoUrl Its photo; `null` for none.
 * @property photoCredit Who took the photo and its licence, when it does not come from the recipe's source; `null`
 *   otherwise.
 * @property videoUrl Its video; `null` for none.
 * @property kept The groups of foods the user keeps out of their dishes, which this one respects, such as « Piment ».
 * @property people How many people the quantities are for.
 * @property lineFactor What the recipe's quantities are multiplied by for [people], each eating one portion of the
 *   user.
 * @property lines The ingredient lines, for [people].
 * @property steps The steps, in order, with the duration each names.
 * @property nutrition What one portion of the user brings.
 * @property origin Where the recipe comes from; `null` for a dish of the user without source.
 * @property discovered Whether the recipe was discovered on the sources and is not one of the user's recipes yet.
 */
internal data class RecipeDetail(
    val name: String,
    val minutes: Int?,
    val keepsDays: Int,
    val photoUrl: String?,
    val photoCredit: PhotoCredit?,
    val videoUrl: String?,
    val kept: List<String>,
    val people: Int,
    val lineFactor: Double,
    val lines: List<ScaledLine>,
    val steps: List<DishStep>,
    val nutrition: PortionNutrition,
    val origin: RecipeOrigin?,
    val discovered: Boolean,
)
