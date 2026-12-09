package com.tiop.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.ai.AiKeyRepository
import com.tiop.core.ai.KeyCheck
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.cauri.CauriLink
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.data.youtube.ChannelRepository
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.TiopStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Reads the user's settings for « Réglages » and saves what they change. */
// One action per setting of the screen: the count grows with its sections.
@Suppress("TooManyFunctions")
@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val preferences: UserPreferencesRepository,
    profiles: NutritionProfileRepository,
    private val keys: AiKeyRepository,
    exclusions: ExclusionRepository,
    private val cauri: CauriLink,
    channels: ChannelRepository,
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
                ai = null,
                exclusions = null,
                cauri = null,
                channelCount = null,
            )
        },
        combine(preferences.mealsPerDay, preferences.householdSize, preferences.baseCuisine, ::Triple),
        combine(keys.hasClaudeKey, preferences.claudeModel, keys.hasGeminiKey) { claude, model, gemini ->
            AiSettings(hasClaudeKey = claude, claudeModel = model, hasGeminiKey = gemini)
        },
        combine(exclusions.exclusions, cauri.status) { excluded, link -> excluded to link },
        channels.channels.map { it.size },
    ) { state, (mealsPerDay, householdSize, baseCuisine), ai, (excluded, link), channelCount ->
        state.copy(
            mealsPerDay = mealsPerDay,
            householdSize = householdSize,
            baseCuisine = baseCuisine,
            ai = ai,
            exclusions = excluded,
            cauri = link,
            channelCount = channelCount,
        )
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
            ai = null,
            exclusions = null,
            cauri = null,
            channelCount = null,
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

    override suspend fun saveClaudeKey(text: String): KeyCheck = keys.saveClaudeKey(text)

    override fun clearClaudeKey() {
        viewModelScope.launch { keys.clearClaudeKey() }
    }

    override fun onClaudeModelSelected(model: String) {
        viewModelScope.launch { preferences.setClaudeModel(model) }
    }

    override suspend fun saveGeminiKey(text: String): KeyCheck = keys.saveGeminiKey(text)

    override fun clearGeminiKey() {
        viewModelScope.launch { keys.clearGeminiKey() }
    }

    override fun onStyleSelected(style: TiopStyle) {
        viewModelScope.launch { preferences.setStyle(style) }
    }

    companion object {
        /** How many people the user can cook for. */
        val HOUSEHOLD_RANGE = 1..20

        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }

    override fun onCauriLinked(on: Boolean) {
        viewModelScope.launch { cauri.setLinked(on) }
    }
}
