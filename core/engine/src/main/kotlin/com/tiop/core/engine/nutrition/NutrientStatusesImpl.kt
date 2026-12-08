package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [NutrientStatuses]. Public so that the app's Hilt modules can bind it. */
@Singleton
class NutrientStatusesImpl @Inject constructor() : NutrientStatuses {
    override fun statusOf(nutrient: Nutrient, amount: Double?, zone: NutrientZone?): NutrientStatus? =
        if (amount != null && zone != null) {
            // A nutrient to limit ignores a minimum, even one the user set by hand.
            val min = zone.min.takeUnless { nutrient.limit }
            when {
                zone.max != null && amount > zone.max -> NutrientStatus.Excess
                min != null && amount < min -> NutrientStatus.NotEnough
                else -> NutrientStatus.Good
            }
        } else {
            null
        }
}
