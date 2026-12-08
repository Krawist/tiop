package com.tiop.core.data.nutrition

import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.NeedBasis
import com.tiop.core.engine.nutrition.NutrientSource

/**
 * What the sheet of a nutrient explains beyond its figure: the user's need and where to find the nutrient.
 *
 * @property basis The figures the day's needs come from; `null` while the profile is too partial.
 * @property goal The user's goal.
 * @property zone The good zone of the nutrient that day; `null` when it has none.
 * @property adjusted Whether the user set the zone by hand, under the Custom goal.
 * @property sources The ingredients of the catalogue that bring the most of it in the portion of a dish.
 */
data class NutrientDetails(
    val basis: NeedBasis?,
    val goal: NutritionGoal,
    val zone: NutrientZone?,
    val adjusted: Boolean,
    val sources: List<NutrientSource>,
)
