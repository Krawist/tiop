package com.tiop.feature.settings.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.activity.ActivityReader
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.SportTiming
import com.tiop.core.engine.text.parseTimeRange
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * The user's habits in « Santé et nutrition »: the time of the main meal, whether they eat before or after the sport,
 * and the sport days the sessions read from Samsung Health show.
 */
@HiltViewModel
internal class HabitsViewModel @Inject constructor(
    private val profiles: NutritionProfileRepository,
    private val activity: ActivityReader,
) : ViewModel(),
    HabitsActions {
    /** The habits; `null` while they load. */
    val uiState: StateFlow<HabitsUiState?> = combine(profiles.profile, activity.seenSportDays) { profile, seen ->
        HabitsUiState(
            mealFrom = profile.mealFrom,
            mealTo = profile.mealTo,
            sportTiming = profile.sportTiming,
            seenSportDays = seen,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    override fun saveMealWindow(text: String): Boolean {
        val window = parseTimeRange(text)
        window?.let { (from, to) -> updateProfile { it.copy(mealFrom = from, mealTo = to) } }
        return window != null
    }

    override fun onSportTimingSelected(timing: SportTiming) {
        updateProfile { it.copy(sportTiming = timing) }
    }

    override fun onUseSeenSportDays() {
        viewModelScope.launch {
            activity.seenSportDays.first()?.let { days ->
                profiles.saveProfile(profiles.profile.first().copy(sportDays = days))
            }
        }
    }

    /** Saves the profile that [update] makes from the saved one. */
    private fun updateProfile(update: (NutritionProfile) -> NutritionProfile) {
        viewModelScope.launch { profiles.saveProfile(update(profiles.profile.first())) }
    }
}
