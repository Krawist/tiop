package com.tiop.feature.settings.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.preferences.ReminderSettingsRepository
import com.tiop.core.engine.text.parseTime
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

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
        val time = parseTime(text)
        time?.let { viewModelScope.launch { settings.setMorningTime(it) } }
        return time != null
    }

    /** Saves the meal time the user wrote; an empty text lets Tiop learn it again. Returns whether it is valid. */
    fun saveMeal(text: String): Boolean {
        val blank = text.isBlank()
        val time = parseTime(text)
        if (blank || time != null) viewModelScope.launch { settings.setMealTime(time) }
        return blank || time != null
    }
}
