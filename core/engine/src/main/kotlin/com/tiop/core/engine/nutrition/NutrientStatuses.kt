package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone

/** Where an amount of a nutrient stands against its good zone. Statuses are computed when read, never stored. */
interface NutrientStatuses {
    /**
     * Reads the [amount] of a [nutrient] and its good [zone], and returns its [NutrientStatus]: below the minimum is
     * not enough, above the maximum is excess, anything else is good. A nutrient to limit is never « not enough ».
     * Returns `null` when the amount or the zone is unknown.
     */
    fun statusOf(nutrient: Nutrient, amount: Double?, zone: NutrientZone?): NutrientStatus?
}
