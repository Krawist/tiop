package com.tiop.core.data.preferences

import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

/** When Tiop asks in the morning and suggests before the meal. */
interface ReminderSettingsRepository {
    /** The time of the morning question, 7:45 until the user sets one. */
    val morningTime: Flow<LocalTime>

    /** The time of the suggestion before the meal the user set; `null` while Tiop learns it from the history. */
    val mealTime: Flow<LocalTime?>

    /** Sets the time of the morning question. */
    suspend fun setMorningTime(time: LocalTime)

    /** Sets the time of the suggestion before the meal; `null` lets Tiop learn it again. */
    suspend fun setMealTime(time: LocalTime?)
}
