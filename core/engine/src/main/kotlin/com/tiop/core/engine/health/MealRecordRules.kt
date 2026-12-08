package com.tiop.core.engine.health

import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.model.Nutrient
import java.time.ZoneId

/** Turns a logged meal into what Health Connect receives. */
interface MealRecordRules {
    /**
     * Reads the [meal], the [name] of its dish and the [amounts] its portions bring, and creates its [MealRecord] in
     * the time [zone], at [version]. A nutrient unknown (`null`) is left out.
     */
    fun recordOf(meal: MealLog, name: String, amounts: Map<Nutrient, Double?>, zone: ZoneId, version: Long): MealRecord
}
