package com.tiop.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.model.Cuisine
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
) : ViewModel(),
    SettingsActions {
    val uiState: StateFlow<SettingsUiState> = combine(
        combine(preferences.style, profiles.profile, preferences.firstName) { style, profile, firstName ->
            SettingsUiState(
                style = style,
                profile = profile,
                firstName = firstName.orEmpty(),
                mealsPerDay = null,
                householdSize = null,
                baseCuisine = null,
            )
        },
        preferences.mealsPerDay,
        preferences.householdSize,
        preferences.baseCuisine,
    ) { state, mealsPerDay, householdSize, baseCuisine ->
        state.copy(mealsPerDay = mealsPerDay, householdSize = householdSize, baseCuisine = baseCuisine)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        SettingsUiState(
            style = null,
            profile = null,
            firstName = null,
            mealsPerDay = null,
            householdSize = null,
            baseCuisine = null,
        ),
    )

    override fun saveFirstName(text: String): Boolean {
        viewModelScope.launch { preferences.setFirstName(text.trim()) }
        return true
    }

    override fun onMealsPerDaySelected(mealsPerDay: Int) {
        viewModelScope.launch { preferences.setMealsPerDay(mealsPerDay) }
    }

    override fun saveHouseholdSize(text: String): Boolean {
        val size = text.trim().toIntOrNull()?.takeIf { it in HOUSEHOLD_RANGE }
        size?.let { viewModelScope.launch { preferences.setHouseholdSize(it) } }
        return size != null
    }

    override fun onBaseCuisineSelected(cuisine: Cuisine) {
        viewModelScope.launch { preferences.setBaseCuisine(cuisine) }
    }

    override fun onStyleSelected(style: TiopStyle) {
        viewModelScope.launch { preferences.setStyle(style) }
    }

    companion object {
        /** How many people the user can cook for. */
        val HOUSEHOLD_RANGE = 1..20

        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
