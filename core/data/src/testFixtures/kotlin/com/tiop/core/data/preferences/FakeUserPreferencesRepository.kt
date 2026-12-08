package com.tiop.core.data.preferences

import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.TiopStyle
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory [UserPreferencesRepository] for tests, with the same defaults as the real one. */
class FakeUserPreferencesRepository : UserPreferencesRepository {
    override val onboardingCompleted = MutableStateFlow(false)
    override val firstName = MutableStateFlow<String?>(null)
    override val mealsPerDay = MutableStateFlow(1)
    override val householdSize = MutableStateFlow(1)
    override val baseCuisine = MutableStateFlow(Cuisine.Cameroonian)

    override val claudeKey = MutableStateFlow<String?>(null)

    override val geminiKey = MutableStateFlow<String?>(null)

    override val claudeModel = MutableStateFlow("claude-fable-5-2")

    override val foodTableVersion = MutableStateFlow(0)

    override val style = MutableStateFlow(TiopStyle.Classic)

    override suspend fun setOnboardingCompleted() {
        onboardingCompleted.value = true
    }

    override suspend fun setFirstName(firstName: String) {
        this.firstName.value = firstName
    }

    override suspend fun setMealsPerDay(mealsPerDay: Int) {
        this.mealsPerDay.value = mealsPerDay
    }

    override suspend fun setHouseholdSize(householdSize: Int) {
        this.householdSize.value = householdSize
    }

    override suspend fun setFoodTableVersion(version: Int) {
        foodTableVersion.value = version
    }

    override suspend fun setClaudeKey(encryptedKey: String?) {
        claudeKey.value = encryptedKey
    }

    override suspend fun setGeminiKey(encryptedKey: String?) {
        geminiKey.value = encryptedKey
    }

    override suspend fun setClaudeModel(model: String) {
        claudeModel.value = model
    }

    override suspend fun setBaseCuisine(cuisine: Cuisine) {
        baseCuisine.value = cuisine
    }

    override suspend fun setStyle(style: TiopStyle) {
        this.style.value = style
    }
}
