package com.tiop.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.TiopStyle
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [UserPreferencesRepository], on DataStore. */
@Singleton
internal class UserPreferencesRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
    UserPreferencesRepository {
    override val onboardingCompleted: Flow<Boolean> = dataStore.data.map { it[OnboardingCompleted] ?: false }

    override val firstName: Flow<String?> = dataStore.data.map { it[FirstName] }

    override val mealsPerDay: Flow<Int> = dataStore.data.map { it[MealsPerDay] ?: 1 }

    override val householdSize: Flow<Int> = dataStore.data.map { it[HouseholdSize] ?: 1 }

    override val style: Flow<TiopStyle> = dataStore.data.map { it[Style].toEnumOr(TiopStyle.Classic) }

    override val nutritionGoal: Flow<NutritionGoal> = dataStore.data.map {
        it[Goal].toEnumOr(NutritionGoal.Maintain)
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

    override suspend fun setStyle(style: TiopStyle) {
        dataStore.edit { it[Style] = style.name }
    }

    override suspend fun setNutritionGoal(goal: NutritionGoal) {
        dataStore.edit { it[Goal] = goal.name }
    }

    private companion object {
        val OnboardingCompleted = booleanPreferencesKey("onboarding_completed")
        val FirstName = stringPreferencesKey("first_name")
        val MealsPerDay = intPreferencesKey("meals_per_day")
        val HouseholdSize = intPreferencesKey("household_size")
        val Style = stringPreferencesKey("style")
        val Goal = stringPreferencesKey("nutrition_goal")
    }
}

/**
 * Returns the value of [T] named by this text, or [default] when there is none or the name is unknown, such as a value
 * renamed in a later version.
 */
private inline fun <reified T : Enum<T>> String?.toEnumOr(default: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: default
