package com.tiop.feature.settings.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.health.MealSender
import com.tiop.core.data.nutrition.NeedsReader
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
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
    private val needs: DailyNeeds,
    sender: MealSender,
    needsToday: NeedsReader,
    private val clock: Clock,
) : ViewModel(),
    HealthActions {
    val uiState: StateFlow<HealthUiState?> = combine(
        profiles.profile,
        profiles.overrides,
        needsToday.needsToday,
        sender.lastSentAt,
    ) { profile, overrides, day, sent ->
        val today = LocalDate.now(clock)
        val sentAt = sent?.atZone(clock.zone)
        HealthUiState(
            profile = profile,
            // The needs of a reference adult would read as the user's own: a partial profile shows none.
            zones = day.zones.takeUnless { day.estimated }.orEmpty(),
            basis = day.basis,
            adjusted = if (profile.goal == NutritionGoal.Custom) overrides.map { it.nutrient }.toSet() else emptySet(),
            sentToday = sentAt?.takeIf { it.toLocalDate() == today }?.toLocalTime(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    override fun saveWeight(text: String): Boolean = parseNumber(text, WEIGHT_RANGE)
        ?.also { weight ->
            // A weight typed now stays until Samsung Health measures a newer one.
            updateProfile { it.copy(weightKg = weight, weightUpdatedAt = clock.instant(), weightFromHealth = false) }
        } != null

    override fun saveHeight(text: String): Boolean = parseNumber(text, HEIGHT_RANGE)
        ?.also { height -> updateProfile { it.copy(heightCm = height) } } != null

    override fun saveAge(text: String): Boolean = parseNumber(text, AGE_RANGE)
        ?.also { age -> updateProfile { it.copy(ageYears = age.toInt()) } } != null

    override fun onGoalSelected(goal: NutritionGoal) {
        viewModelScope.launch {
            val profile = profiles.profile.first()
            if (goal == NutritionGoal.Custom && profile.goal != NutritionGoal.Custom) {
                val overrides = profiles.overrides.first()
                profiles.replaceOverrides(
                    startingOverrides(
                        needs = needs,
                        profile = profile,
                        date = LocalDate.now(clock),
                        overrides = overrides,
                    ),
                )
            }
            profiles.saveProfile(profile.copy(goal = goal))
        }
    }

    override fun saveZone(nutrient: Nutrient, minText: String, maxText: String): ZoneError? {
        val min = parseBound(minText)
        val max = parseBound(maxText)
        val error = when {
            min.isFailure || max.isFailure -> ZoneError.NotANumber
            min.getOrNull() == null && max.getOrNull() == null -> ZoneError.Empty
            (min.getOrNull() ?: 0.0) > (max.getOrNull() ?: Double.MAX_VALUE) -> ZoneError.MinAboveMax
            else -> null
        }
        if (error == null) {
            val zone = NutrientZoneOverride(nutrient = nutrient, min = min.getOrNull(), max = max.getOrNull())
            viewModelScope.launch { profiles.saveOverride(zone) }
        }
        return error
    }

    override fun resetZone(nutrient: Nutrient) {
        viewModelScope.launch { profiles.deleteOverride(nutrient) }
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
