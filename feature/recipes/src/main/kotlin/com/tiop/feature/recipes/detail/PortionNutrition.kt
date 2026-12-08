package com.tiop.feature.recipes.detail

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone

/**
 * What one portion of the user brings, against the good zones of their day.
 *
 * @property amounts The amount of each nutrient in the portion, in its unit; `null` when unknown.
 * @property zones The good zone of each nutrient today; a nutrient missing has no zone.
 * @property statuses Where each amount stands in its zone; `null` when the amount or the zone is unknown.
 */
internal data class PortionNutrition(
    val amounts: Map<Nutrient, Double?>,
    val zones: Map<Nutrient, NutrientZone>,
    val statuses: Map<Nutrient, NutrientStatus?>,
)
