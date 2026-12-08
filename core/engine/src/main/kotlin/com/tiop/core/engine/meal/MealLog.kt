package com.tiop.core.engine.meal

import java.time.Instant

/**
 * A meal the user ate.
 *
 * @property id Stable identifier.
 * @property dishId The dish eaten.
 * @property eatenAt When it was eaten.
 * @property portions How many usual portions the user ate, such as 1.5 for a large one.
 * @property origin Where it came from.
 * @property cookedBy Who cooked it, such as « Maman »; `null` when the user did, or when it was bought.
 * @property placeId The place it was bought at; `null` when it was not bought or the place is unknown.
 * @property priceFcfa What it cost, in CFA francs; `null` when it was not bought or the price is unknown.
 * @property photoUri The photo of the meal; `null` for none.
 * @property healthRecordId The client record ID of the meal in Health Connect, stable so a new send replaces the last.
 * @property healthSentAt When it was last sent to Health Connect; `null` until it is.
 */
data class MealLog(
    val id: String,
    val dishId: String,
    val eatenAt: Instant,
    val portions: Double,
    val origin: MealOrigin,
    val cookedBy: String?,
    val placeId: String?,
    val priceFcfa: Int?,
    val photoUri: String?,
    val healthRecordId: String,
    val healthSentAt: Instant?,
)
