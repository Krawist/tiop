package com.tiop.core.data.database.entity

import androidx.room.Entity
import java.time.LocalDate

/**
 * What Samsung Health knew of one user's effort on one day, as last read.
 *
 * @property userId Identifier of the user.
 * @property date The day.
 * @property activeCalories The calories burned by moving, in kilocalories; `null` when not read.
 * @property sessionEnds When each exercise session ended, as epoch milliseconds separated by commas; empty for none,
 *   `null` when not read.
 * @property steps The steps walked; `null` when not read.
 */
@Entity(tableName = "day_activities", primaryKeys = ["userId", "date"])
internal data class DayActivityEntity(
    val userId: String,
    val date: LocalDate,
    val activeCalories: Double?,
    val sessionEnds: String?,
    val steps: Long?,
)
