package com.tiop.core.data.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionProfile
import kotlinx.coroutines.flow.Flow

/** The user's nutrition profile and the good zones they set by hand. */
interface NutritionProfileRepository {
    /**
     * The profile, again after each change. Until it is saved once, it is empty: no body figures, no sport day, the
     * [com.tiop.core.engine.model.NutritionGoal.Maintain] goal and no sending to Health Connect.
     */
    val profile: Flow<NutritionProfile>

    /** The zones the user set by hand, one per nutrient at most, again after each change. */
    val overrides: Flow<Collection<NutrientZoneOverride>>

    /** Saves the [profile]; every status follows at once. */
    suspend fun saveProfile(profile: NutritionProfile)

    /** Saves a zone set by hand, replacing the one of the same nutrient. */
    suspend fun saveOverride(override: NutrientZoneOverride)

    /** Replaces every zone set by hand with [overrides]; the nutrients without one get back their computed zone. */
    suspend fun replaceOverrides(overrides: Collection<NutrientZoneOverride>)

    /** Gives the [nutrient] back its computed zone (« Auto »). */
    suspend fun deleteOverride(nutrient: Nutrient)
}
