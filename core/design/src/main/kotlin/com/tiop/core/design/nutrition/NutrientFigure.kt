package com.tiop.core.design.nutrition

import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone

/**
 * One nutritional figure as the nutrition components show it.
 *
 * @property name Name of the nutrient, such as « Protéines ».
 * @property amount How much there is, in [unit]; `null` when it is unknown, shown as « — ».
 * @property unit Unit of [amount] and of the [zone].
 * @property zone The good zone for the day; `null` when the profile is too partial to compute it.
 * @property status Where [amount] stands in the [zone]; `null` when either is unknown.
 */
data class NutrientFigure(
    val name: String,
    val amount: Double?,
    val unit: NutrientUnit,
    val zone: NutrientZone?,
    val status: NutrientStatus?,
)
