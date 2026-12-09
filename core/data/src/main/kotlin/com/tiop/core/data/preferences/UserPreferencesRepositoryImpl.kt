package com.tiop.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.tip.NutritionTip
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [UserPreferencesRepository], on DataStore. */
// One value and one setter per preference.
@Suppress("TooManyFunctions")
@Singleton
internal class UserPreferencesRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
    UserPreferencesRepository {
    override val onboardingCompleted: Flow<Boolean> = dataStore.data.map { it[OnboardingCompleted] ?: false }

    override val firstName: Flow<String?> = dataStore.data.map { it[FirstName] }

    override val mealsPerDay: Flow<Int> = dataStore.data.map { it[MealsPerDay] ?: 1 }

    override val householdSize: Flow<Int> = dataStore.data.map { it[HouseholdSize] ?: 1 }

    override val baseCuisine: Flow<Cuisine> = dataStore.data.map { it[BaseCuisine].toEnumOr(Cuisine.Cameroonian) }

    override val claudeKey: Flow<String?> = dataStore.data.map { it[ClaudeKey] }

    override val geminiKey: Flow<String?> = dataStore.data.map { it[GeminiKey] }

    override val claudeModel: Flow<String> = dataStore.data.map { it[ClaudeModel] ?: DEFAULT_CLAUDE_MODEL }

    override fun foodTableVersion(table: String): Flow<Int> = dataStore.data.map { it[foodTableVersionKey(table)] ?: 0 }

    override val catalogueVersion: Flow<Int> = dataStore.data.map { it[CatalogueVersion] ?: 0 }

    override val style: Flow<TiopStyle> = dataStore.data.map { it[Style].toEnumOr(TiopStyle.Classic) }

    override val lastTip: Flow<NutritionTip?> = dataStore.data.map { preferences ->
        NutritionTip.entries.firstOrNull { it.name == preferences[LastTip] }
    }

    override suspend fun setOnboardingCompleted() {
        dataStore.edit { it[OnboardingCompleted] = true }
    }

    override suspend fun setFirstName(firstName: String) {
        dataStore.edit { it[FirstName] = firstName }
    }

    override suspend fun setMealsPerDay(mealsPerDay: Int) {
        dataStore.edit { it[MealsPerDay] = mealsPerDay }
    }

    override suspend fun setHouseholdSize(householdSize: Int) {
        dataStore.edit { it[HouseholdSize] = householdSize }
    }

    override suspend fun setFoodTableVersion(table: String, version: Int) {
        dataStore.edit { it[foodTableVersionKey(table)] = version }
    }

    override suspend fun setCatalogueVersion(version: Int) {
        dataStore.edit { it[CatalogueVersion] = version }
    }

    override suspend fun setClaudeKey(encryptedKey: String?) {
        dataStore.edit { preferences ->
            encryptedKey?.let { preferences[ClaudeKey] = it } ?: preferences.remove(ClaudeKey)
        }
    }

    override suspend fun setGeminiKey(encryptedKey: String?) {
        dataStore.edit { preferences ->
            encryptedKey?.let { preferences[GeminiKey] = it } ?: preferences.remove(GeminiKey)
        }
    }

    override suspend fun setClaudeModel(model: String) {
        dataStore.edit { it[ClaudeModel] = model }
    }

    override suspend fun setBaseCuisine(cuisine: Cuisine) {
        dataStore.edit { it[BaseCuisine] = cuisine.name }
    }

    override suspend fun setStyle(style: TiopStyle) {
        dataStore.edit { it[Style] = style.name }
    }

    override suspend fun setLastTip(tip: NutritionTip) {
        dataStore.edit { it[LastTip] = tip.name }
    }

    private companion object {
        val OnboardingCompleted = booleanPreferencesKey("onboarding_completed")
        val FirstName = stringPreferencesKey("first_name")
        val MealsPerDay = intPreferencesKey("meals_per_day")
        val HouseholdSize = intPreferencesKey("household_size")
        val Style = stringPreferencesKey("style")
        val BaseCuisine = stringPreferencesKey("base_cuisine")
        val ClaudeKey = stringPreferencesKey("claude_key")
        val CatalogueVersion = intPreferencesKey("catalogue_version")
        val GeminiKey = stringPreferencesKey("gemini_key")
        val ClaudeModel = stringPreferencesKey("claude_model")
        val LastTip = stringPreferencesKey("last_tip")

        /** Returns the key of the version of the food composition [table] last imported. */
        fun foodTableVersionKey(table: String) = intPreferencesKey("food_table_version_$table")

        // The most capable Claude model, as the specification asks.
        const val DEFAULT_CLAUDE_MODEL = "claude-fable-5-2"
    }
}

/**
 * Returns the value of [T] named by this text, or [default] when there is none or the name is unknown, such as a value
 * renamed in a later version.
 */
private inline fun <reified T : Enum<T>> String?.toEnumOr(default: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: default
