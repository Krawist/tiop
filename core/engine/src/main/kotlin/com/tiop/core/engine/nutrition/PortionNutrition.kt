package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone

/**
 * What some food brings, such as one portion of a dish or the meals of a day, against the good zones of the day.
 *
 * @property amounts The amount of each nutrient, in its unit; `null` when unknown.
 * @property zones The good zone of each nutrient today; a nutrient missing has no zone.
 * @property statuses Where each amount stands in its zone; `null` when the amount or the zone is unknown.
 * @property estimated Whether the zones are those of a reference adult, the user's profile being partial.
 */
data class PortionNutrition(
    val amounts: Map<Nutrient, Double?>,
    val zones: Map<Nutrient, NutrientZone>,
    val statuses: Map<Nutrient, NutrientStatus?>,
    val estimated: Boolean = false,
)
