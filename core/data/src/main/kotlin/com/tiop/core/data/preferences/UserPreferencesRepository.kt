package com.tiop.core.data.preferences

import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.TiopStyle
import kotlinx.coroutines.flow.Flow

/** Small user settings that are not business data. The Room database will hold everything else. */
interface UserPreferencesRepository {
    /** Whether the user went through « Bienvenue »; `false` until then. */
    val onboardingCompleted: Flow<Boolean>

    /** The user's first name; `null` until they give it. */
    val firstName: Flow<String?>

    /** How many meals the user eats a day; 1 until changed. */
    val mealsPerDay: Flow<Int>

    /** How many people the user cooks for, themselves included; 1 until changed. */
    val householdSize: Flow<Int>

    /** How the screens look; [TiopStyle.Classic] until changed. */
    val style: Flow<TiopStyle>

    /** What the user wants from their meals; [NutritionGoal.Maintain] until changed. */
    val nutritionGoal: Flow<NutritionGoal>

    /** Remembers that the user went through « Bienvenue »: the app then opens on Aujourd'hui. */
    suspend fun setOnboardingCompleted()

    /** Saves the user's [firstName]. */
    suspend fun setFirstName(firstName: String)

    /** Saves how many meals the user eats a day. */
    suspend fun setMealsPerDay(mealsPerDay: Int)

    /** Saves how many people the user cooks for. */
    suspend fun setHouseholdSize(householdSize: Int)

    /** Saves how the screens look; every screen follows at once. */
    suspend fun setStyle(style: TiopStyle)

    /** Saves what the user wants from their meals. */
    suspend fun setNutritionGoal(goal: NutritionGoal)
}
