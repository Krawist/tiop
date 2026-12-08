package com.tiop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.feature.recipes.importing.ImportRequest
import com.tiop.feature.today.reminder.ReminderTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Reads what the root of the app needs: whether the onboarding is done, the display style, and the screen a reminder
 * asks for.
 */
@HiltViewModel
internal class MainViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository,
    review: WeekReview,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> =
        combine(preferences.onboardingCompleted, preferences.style, review.state) { onboardingCompleted, style, week ->
            MainUiState.Ready(onboardingCompleted = onboardingCompleted, style = style, mood = week.mood)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), MainUiState.Loading)

    private val asked = MutableStateFlow(AppOpening(reminder = null, shared = null, file = null))

    /**
     * What a notification or another app asks to open, until its screen is open; kept here rather than in the
     * activity, which Android may create again while the app starts.
     */
    val opening: StateFlow<AppOpening> = asked.asStateFlow()

    /** Asks to open the screen of the reminder [target]. */
    fun onReminder(target: ReminderTarget) {
        asked.update { it.copy(reminder = target) }
    }

    /** Asks to import what another app shared, the [request]. */
    fun onShared(request: ImportRequest) {
        asked.update { it.copy(shared = request) }
    }

    /** Asks to open the Tiop file at [uri] a friend sent. */
    fun onFile(uri: String) {
        asked.update { it.copy(file = uri) }
    }

    /** Forgets what was asked, once its screen is open. */
    fun onOpened() {
        asked.value = AppOpening(reminder = null, shared = null, file = null)
    }

    /** Remembers that the user went through « Bienvenue ». */
    fun onOnboardingCompleted() {
        viewModelScope.launch { preferences.setOnboardingCompleted() }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
