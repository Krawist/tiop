package com.tiop.feature.settings.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.preferences.ReminderSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60

// A time as people write it: « 7:45 », « 07h45 », « 13 h 30 » or « 7h ».
private val TimeText = Regex("""^(\d{1,2})\s*[:hH.]\s*(\d{2})?$""")

/** « Rappels »: the times of the morning question and of the suggestion before the meal. */
@HiltViewModel
internal class RemindersViewModel @Inject constructor(private val settings: ReminderSettingsRepository) :
    ViewModel() {
    /** The times; both `null` while they load. */
    val uiState: StateFlow<RemindersUiState> = combine(settings.morningTime, settings.mealTime) { morning, meal ->
        RemindersUiState(morning = morning, meal = meal)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), RemindersUiState(null, null))

    /** Saves the morning time the user wrote, such as « 7:45 »; returns whether it is a time. */
    fun saveMorning(text: String): Boolean {
        val time = timeOf(text)
        time?.let { viewModelScope.launch { settings.setMorningTime(it) } }
        return time != null
    }

    /** Saves the meal time the user wrote; an empty text lets Tiop learn it again. Returns whether it is valid. */
    fun saveMeal(text: String): Boolean {
        val blank = text.isBlank()
        val time = timeOf(text)
        if (blank || time != null) viewModelScope.launch { settings.setMealTime(time) }
        return blank || time != null
    }

    /** Reads a time as people write it, such as « 13h30 »; `null` when it is not one. */
    private fun timeOf(text: String): LocalTime? = TimeText.matchEntire(text.trim())?.let { match ->
        val hour = match.groupValues[1].toInt()
        val minute = match.groupValues[2].ifEmpty { "0" }.toInt()
        if (hour < HOURS_PER_DAY && minute < MINUTES_PER_HOUR) LocalTime.of(hour, minute) else null
    }
}
