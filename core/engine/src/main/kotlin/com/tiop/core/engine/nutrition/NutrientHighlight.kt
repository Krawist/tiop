package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus

/**
 * A nutrient that stands out in what a dish brings, shown beside the dish with its status.
 *
 * @property nutrient The nutrient.
 * @property status Where its amount stands in its good zone.
 */
data class NutrientHighlight(val nutrient: Nutrient, val status: NutrientStatus)
