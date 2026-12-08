package com.tiop.core.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.model.SportTiming
import java.time.DayOfWeek
import java.time.Instant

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
 * @property sendToHealthConnect Whether Tiop is linked to Samsung Health.
 * @property weightUpdatedAt When the weight was given or measured, as epoch milliseconds; `null` when unknown.
 * @property weightFromHealth Whether the weight was read from Samsung Health.
 * @property mealFrom When the main meal starts, in minutes after midnight; `null` until set.
 * @property mealTo When the main meal ends, in minutes after midnight; `null` until set.
 * @property sportTiming Whether the user eats before or after the sport.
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
    val weightUpdatedAt: Instant?,
    @ColumnInfo(defaultValue = "0") val weightFromHealth: Boolean,
    val mealFrom: Int?,
    val mealTo: Int?,
    @ColumnInfo(defaultValue = "AfterSport") val sportTiming: SportTiming,
)
