package com.tiop.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SECONDS_PER_MINUTE = 60

// Times are kept as minutes after midnight.
private val MorningTime = intPreferencesKey("morning_time")
private val MealTime = intPreferencesKey("meal_time")
private val DEFAULT_MORNING_TIME: LocalTime = LocalTime.of(7, 45)

/** Default implementation for [ReminderSettingsRepository], on the preferences' DataStore. */
@Singleton
internal class ReminderSettingsRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
    ReminderSettingsRepository {
    override val morningTime: Flow<LocalTime> =
        dataStore.data.map { preferences -> preferences[MorningTime]?.let(::timeOf) ?: DEFAULT_MORNING_TIME }

    override val mealTime: Flow<LocalTime?> = dataStore.data.map { preferences -> preferences[MealTime]?.let(::timeOf) }

    override suspend fun setMorningTime(time: LocalTime) {
        dataStore.edit { it[MorningTime] = minutesOf(time) }
    }

    override suspend fun setMealTime(time: LocalTime?) {
        dataStore.edit { preferences ->
            if (time == null) preferences.remove(MealTime) else preferences[MealTime] = minutesOf(time)
        }
    }
}

/** Returns the time [minutes] after midnight. */
private fun timeOf(minutes: Int): LocalTime = LocalTime.ofSecondOfDay(minutes.toLong() * SECONDS_PER_MINUTE)

/** Returns how many minutes after midnight the [time] is. */
private fun minutesOf(time: LocalTime): Int = time.toSecondOfDay() / SECONDS_PER_MINUTE
