package com.tiop.core.engine.model

/**
 * The good zone of a nutrient for one day: below it the nutrient is not enough, above it in excess.
 *
 * @property min Lowest good amount, in the nutrient's unit; `null` for a nutrient to limit, whose zone starts at zero.
 * @property max Highest good amount, in the nutrient's unit; `null` when there is no useful maximum.
 */
data class NutrientZone(val min: Double?, val max: Double?)
