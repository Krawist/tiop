package com.tiop.core.engine.health

import com.tiop.core.engine.model.Nutrient
import java.time.Instant
import java.time.ZoneOffset

/**
 * A meal as it is sent to Health Connect.
 *
 * @property clientRecordId The meal's stable identifier in Health Connect, so that a new send replaces it.
 * @property version Higher at each send, so that Health Connect keeps the latest.
 * @property name The dish.
 * @property eatenAt When it was eaten.
 * @property offset The time zone offset of [eatenAt].
 * @property mealType When in the day it was eaten.
 * @property amounts The nutrients known, in their units; a nutrient unknown is left out, never sent as zero.
 */
data class MealRecord(
    val clientRecordId: String,
    val version: Long,
    val name: String,
    val eatenAt: Instant,
    val offset: ZoneOffset,
    val mealType: MealType,
    val amounts: Map<Nutrient, Double>,
)
