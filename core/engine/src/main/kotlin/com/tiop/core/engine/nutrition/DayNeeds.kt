package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone

/**
 * The needs of one day.
 *
 * @property zones The good zone of each nutrient; a nutrient missing has no zone.
 * @property basis The figures the needs come from; `null` while the profile is too partial.
 * @property sportDay Whether the day counts as a sport day, from the activity read or the usual sport days.
 * @property estimated Whether the zones are those of a reference adult, because the profile lacks the weight, the
 *   height, the age or the sex.
 */
data class DayNeeds(
    val zones: Map<Nutrient, NutrientZone>,
    val basis: NeedBasis?,
    val sportDay: Boolean,
    val estimated: Boolean = false,
)
