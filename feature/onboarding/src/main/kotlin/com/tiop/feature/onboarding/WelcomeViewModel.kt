package com.tiop.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.nutrition.DailyNeeds
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// The energy is rounded to 50 kcal: a figure that reads as an estimate.
private const val ENERGY_STEP = 50

/** Keeps what the user fills in on « Bienvenue », step by step, and saves it when they start. */
@HiltViewModel
internal class WelcomeViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository,
    private val profiles: NutritionProfileRepository,
    private val needs: DailyNeeds,
    private val clock: Clock,
) : ViewModel(),
    WelcomeActions {
    private val state = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = state.asStateFlow()

    /** Keeps the first name as the user types it. */
    override fun onFirstNameChange(firstName: String) {
        state.update { it.copy(firstName = firstName) }
    }

    /** Keeps how many meals the user eats a day. */
    override fun onMealsPerDaySelected(mealsPerDay: Int) {
        state.update { it.copy(mealsPerDay = mealsPerDay) }
    }

    /** Keeps how many people the user cooks for, from the choices « Moi » and « 2 ». */
    override fun onHouseholdSizeSelected(householdSize: Int) {
        state.update { it.copy(householdSize = householdSize) }
    }

    /**
     * Keeps the number of people the user typed after « Plus »; returns `false`, keeping nothing, when it is not a
     * whole number in [LARGE_HOUSEHOLD].
     */
    override fun onLargeHouseholdEntered(text: String): Boolean {
        val size = text.trim().toIntOrNull()?.takeIf { it in LARGE_HOUSEHOLD }
        size?.let { onHouseholdSizeSelected(it) }
        return size != null
    }

    /** Keeps one figure of the body as the user types it. */
    override fun onBodyChange(field: BodyField, text: String) {
        state.update {
            when (field) {
                BodyField.Weight -> it.copy(weight = text)
                BodyField.Height -> it.copy(height = text)
                BodyField.Age -> it.copy(age = text)
            }
        }
    }

    /** Keeps the sex chosen. */
    override fun onSexSelected(sex: Sex) {
        state.update { it.copy(sex = sex) }
    }

    /**
     * Goes to the next step; leaving the body, Tiop works out the energy of a sport day, or [skip]s the figures typed
     * so that it estimates the needs.
     */
    override fun onNext(skip: Boolean) {
        val current = state.value
        val next = WelcomeStep.entries.getOrElse(current.step.ordinal + 1) { WelcomeStep.Ready }
        viewModelScope.launch {
            val filled = if (skip) current.copy(weight = "", height = "", age = "", sex = null) else current
            val energy = if (next == WelcomeStep.Ready) energyOf(filled) else null
            state.value = filled.copy(step = next, energy = energy)
        }
    }

    /** Goes back to the step before; nothing on the first. */
    override fun onBack() {
        state.update { it.copy(step = WelcomeStep.entries.getOrElse(it.step.ordinal - 1) { WelcomeStep.Name }) }
    }

    /** Saves what the user filled in, then calls [onSaved]; an empty first name and figures not given are not saved. */
    fun onStart(onSaved: () -> Unit) {
        val filled = state.value
        viewModelScope.launch {
            filled.firstName.trim().takeIf { it.isNotEmpty() }?.let { preferences.setFirstName(it) }
            preferences.setMealsPerDay(filled.mealsPerDay)
            preferences.setHouseholdSize(filled.householdSize)
            profiles.saveProfile(profileWithBody(profile = profiles.profile.first(), state = filled))
            onSaved()
        }
    }

    /** Returns the energy the user needs on a sport day from what they typed, rounded; `null` without the body. */
    private suspend fun energyOf(filled: WelcomeUiState): Int? {
        val today = LocalDate.now(clock)
        val profile = profileWithBody(profile = profiles.profile.first(), state = filled)
            .copy(sportDays = setOf(today.dayOfWeek))
        return needs.targetEnergy(profile = profile, date = today, activity = null)
            ?.let { (it / ENERGY_STEP).roundToInt() * ENERGY_STEP }
    }

    companion object {
        /** The households « Plus » accepts, beyond the two choices on the screen. */
        val LARGE_HOUSEHOLD = 3..20
    }
}
