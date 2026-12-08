package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.Sex
import java.time.DayOfWeek

/**
 * The nutrition profile of one user.
 *
 * @property userId Identifier of the user it belongs to.
 * @property weightKg Body weight in kilograms; `null` until given.
 * @property heightCm Height in centimetres; `null` until given.
 * @property ageYears Age in years; `null` until given.
 * @property sex Sex the needs are computed for; `null` until given.
 * @property sportDays Days of the week the user does sport; empty for none.
 * @property goal What the user wants from their meals.
 * @property sendToHealthConnect Whether each logged meal is sent to Health Connect.
 */
@Entity(tableName = "nutrition_profiles")
internal data class NutritionProfileEntity(
    @PrimaryKey val userId: String,
    val weightKg: Double?,
    val heightCm: Double?,
    val ageYears: Int?,
    val sex: Sex?,
    val sportDays: Set<DayOfWeek>,
    val goal: NutritionGoal,
    val sendToHealthConnect: Boolean,
)
