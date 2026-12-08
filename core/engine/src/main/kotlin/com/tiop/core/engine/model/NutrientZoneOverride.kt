package com.tiop.core.engine.model

/**
 * A good zone the user set by hand for one nutrient under the [NutritionGoal.Custom] goal. A nutrient without one keeps
 * its computed zone (« Auto »).
 *
 * @property nutrient The nutrient whose zone is replaced.
 * @property min Lowest good amount, in the nutrient's unit; `null` for no minimum.
 * @property max Highest good amount, in the nutrient's unit; `null` for no maximum.
 */
data class NutrientZoneOverride(val nutrient: Nutrient, val min: Double?, val max: Double?)
