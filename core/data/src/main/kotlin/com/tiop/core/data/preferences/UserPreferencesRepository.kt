package com.tiop.core.data.preferences

import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.tip.NutritionTip
import kotlinx.coroutines.flow.Flow

/** Small user settings that are not business data. The Room database holds everything else. */
// One value and one setter per preference.
@Suppress("TooManyFunctions")
interface UserPreferencesRepository {
    /** Whether the user went through « Bienvenue »; `false` until then. */
    val onboardingCompleted: Flow<Boolean>

    /** The user's first name; `null` until they give it. */
    val firstName: Flow<String?>

    /** How many meals the user eats a day; 1 until changed. */
    val mealsPerDay: Flow<Int>

    /** How many people the user cooks for, themselves included; 1 until changed. */
    val householdSize: Flow<Int>

    /** The cooking the user eats most; [Cuisine.Cameroonian] until changed. */
    val baseCuisine: Flow<Cuisine>

    /** How the screens look; [TiopStyle.Classic] until changed. */
    val style: Flow<TiopStyle>

    /** The tip of « Le savais-tu ? » shown last; `null` until one is shown. */
    val lastTip: Flow<NutritionTip?>

    /** The Claude key, encrypted by [com.tiop.core.data.security.SecretCipher]; `null` until the user gives one. */
    val claudeKey: Flow<String?>

    /** The Gemini key, encrypted like [claudeKey]; `null` until the user gives one. */
    val geminiKey: Flow<String?>

    /** The Claude model Tiop asks, such as « claude-fable-5-2 »; a setting, so a cheaper one can replace it. */
    val claudeModel: Flow<String>

    /** Version of the food composition [table] (« fao », « usda ») last imported; 0 until its first import. */
    fun foodTableVersion(table: String): Flow<Int>

    /** Remembers that the food composition [table] of [version] is imported. */
    suspend fun setFoodTableVersion(table: String, version: Int)

    /** Version of the base catalogue last imported; 0 until the first import. */
    val catalogueVersion: Flow<Int>

    /** Remembers that the base catalogue of [version] is imported. */
    suspend fun setCatalogueVersion(version: Int)

    /** Remembers that the user went through « Bienvenue »: the app then opens on Aujourd'hui. */
    suspend fun setOnboardingCompleted()

    /** Saves the user's [firstName]. */
    suspend fun setFirstName(firstName: String)

    /** Saves how many meals the user eats a day. */
    suspend fun setMealsPerDay(mealsPerDay: Int)

    /** Saves how many people the user cooks for. */
    suspend fun setHouseholdSize(householdSize: Int)

    /** Saves the encrypted Claude key; `null` forgets it. */
    suspend fun setClaudeKey(encryptedKey: String?)

    /** Saves the encrypted Gemini key; `null` forgets it. */
    suspend fun setGeminiKey(encryptedKey: String?)

    /** Saves the Claude model Tiop asks. */
    suspend fun setClaudeModel(model: String)

    /** Saves the cooking the user eats most. */
    suspend fun setBaseCuisine(cuisine: Cuisine)

    /** Saves how the screens look; every screen follows at once. */
    suspend fun setStyle(style: TiopStyle)

    /** Remembers the [tip] of « Le savais-tu ? » shown, so that the next one is another. */
    suspend fun setLastTip(tip: NutritionTip)
}
