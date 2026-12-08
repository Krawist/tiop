package com.tiop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Reads what the root of the app needs: whether the onboarding is done, and the display style. */
@HiltViewModel
internal class MainViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository,
    review: WeekReview,
) : ViewModel() {
    val uiState: StateFlow<MainUiState> =
        combine(preferences.onboardingCompleted, preferences.style, review.state) { onboardingCompleted, style, week ->
            MainUiState.Ready(onboardingCompleted = onboardingCompleted, style = style, mood = week.mood)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), MainUiState.Loading)

    /** Remembers that the user went through « Bienvenue ». */
    fun onOnboardingCompleted() {
        viewModelScope.launch { preferences.setOnboardingCompleted() }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
