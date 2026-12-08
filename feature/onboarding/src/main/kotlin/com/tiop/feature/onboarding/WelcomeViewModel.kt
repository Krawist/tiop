package com.tiop.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Keeps what the user fills in on « Bienvenue » and saves it when they start. */
@HiltViewModel
internal class WelcomeViewModel @Inject constructor(private val preferences: UserPreferencesRepository) : ViewModel() {
    private val state = MutableStateFlow(WelcomeUiState(firstName = "", mealsPerDay = 1, householdSize = 1))
    val uiState: StateFlow<WelcomeUiState> = state.asStateFlow()

    /** Keeps the first name as the user types it. */
    fun onFirstNameChange(firstName: String) {
        state.update { it.copy(firstName = firstName) }
    }

    /** Keeps how many meals the user eats a day. */
    fun onMealsPerDaySelected(mealsPerDay: Int) {
        state.update { it.copy(mealsPerDay = mealsPerDay) }
    }

    /** Keeps how many people the user cooks for, from the choices « 1 personne » and « 2 ». */
    fun onHouseholdSizeSelected(householdSize: Int) {
        state.update { it.copy(householdSize = householdSize) }
    }

    /**
     * Keeps the number of people the user typed after « Plus »; returns `false`, keeping nothing, when it is not a
     * whole number in [LARGE_HOUSEHOLD].
     */
    fun onLargeHouseholdEntered(text: String): Boolean {
        val size = text.trim().toIntOrNull()?.takeIf { it in LARGE_HOUSEHOLD }
        size?.let { onHouseholdSizeSelected(it) }
        return size != null
    }

    /** Saves what the user filled in, then calls [onSaved]; an empty first name is not saved. */
    fun onStart(onSaved: () -> Unit) {
        val filled = state.value
        viewModelScope.launch {
            filled.firstName.trim().takeIf { it.isNotEmpty() }?.let { preferences.setFirstName(it) }
            preferences.setMealsPerDay(filled.mealsPerDay)
            preferences.setHouseholdSize(filled.householdSize)
            onSaved()
        }
    }

    companion object {
        /** The households « Plus » accepts, beyond the two choices on the screen. */
        val LARGE_HOUSEHOLD = 3..20
    }
}
