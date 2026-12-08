package com.tiop.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.model.TiopStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Reads the user's settings for « Réglages » and saves what they change. */
@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository,
    profiles: NutritionProfileRepository,
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = combine(preferences.style, profiles.profile) { style, profile ->
        SettingsUiState(style = style, profile = profile)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        SettingsUiState(style = null, profile = null),
    )

    /** Saves the [style] the user chose; every screen follows at once. */
    fun onStyleSelected(style: TiopStyle) {
        viewModelScope.launch { preferences.setStyle(style) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
