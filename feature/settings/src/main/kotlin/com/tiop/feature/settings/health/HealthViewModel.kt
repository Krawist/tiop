package com.tiop.feature.settings.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.nutrition.DailyNeeds
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Reads the nutrition profile and today's needs for « Santé et nutrition », and saves what the user changes. */
@HiltViewModel
internal class HealthViewModel @Inject constructor(
    private val profiles: NutritionProfileRepository,
    needs: DailyNeeds,
    clock: Clock,
) : ViewModel(),
    HealthActions {
    val uiState: StateFlow<HealthUiState?> = combine(profiles.profile, profiles.overrides) { profile, overrides ->
        val today = LocalDate.now(clock)
        HealthUiState(
            profile = profile,
            zones = needs.zones(profile = profile, date = today, overrides = overrides),
            basis = needs.basis(profile = profile, date = today),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    override fun saveWeight(text: String): Boolean =
        saveNumber(text = text, range = WEIGHT_RANGE) { profile, weight -> profile.copy(weightKg = weight) }

    override fun saveHeight(text: String): Boolean =
        saveNumber(text = text, range = HEIGHT_RANGE) { profile, height -> profile.copy(heightCm = height) }

    override fun saveAge(text: String): Boolean = saveNumber(text = text, range = AGE_RANGE) { profile, age ->
        profile.copy(ageYears = age.toInt())
    }

    /**
     * Reads a number in [text], with a comma or a point for decimals, and saves the profile [update] makes with it when
     * it is within [range]. Returns whether it was saved.
     */
    private fun saveNumber(
        text: String,
        range: ClosedFloatingPointRange<Double>,
        update: (NutritionProfile, Double) -> NutritionProfile,
    ): Boolean {
        val number = text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in range }
        number?.let { value -> updateProfile { update(it, value) } }
        return number != null
    }

    override fun onSexSelected(sex: Sex) {
        updateProfile { it.copy(sex = sex) }
    }

    override fun onSportDaysSelected(days: Set<DayOfWeek>) {
        updateProfile { it.copy(sportDays = days) }
    }

    override fun onSendToHealthConnectChanged(send: Boolean) {
        updateProfile { it.copy(sendToHealthConnect = send) }
    }

    /** Saves the profile that [update] makes from the saved one. */
    private fun updateProfile(update: (NutritionProfile) -> NutritionProfile) {
        viewModelScope.launch { profiles.saveProfile(update(profiles.profile.first())) }
    }

    companion object {
        /** Weights the user can enter, in kilograms. */
        val WEIGHT_RANGE = 30.0..300.0

        /** Heights the user can enter, in centimetres. */
        val HEIGHT_RANGE = 100.0..250.0

        /** Ages the user can enter, in years. */
        val AGE_RANGE = 15.0..110.0

        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
