package com.tiop.feature.nutrition

import com.tiop.core.data.nutrition.NutrientDetails
import com.tiop.core.engine.model.Nutrient

/**
 * The nutrient whose sheet is open.
 *
 * @property nutrient The nutrient.
 * @property details The need and the sources its sheet explains.
 */
internal data class OpenNutrient(val nutrient: Nutrient, val details: NutrientDetails)
