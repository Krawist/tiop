package com.tiop.core.data.nutrition

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.NutritionProfileDao
import com.tiop.core.data.database.entity.NutrientZoneOverrideEntity
import com.tiop.core.data.database.entity.NutritionProfileEntity
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SECONDS_PER_MINUTE = 60

/** Default implementation for [NutritionProfileRepository]. */
@Singleton
internal class NutritionProfileRepositoryImpl @Inject constructor(private val dao: NutritionProfileDao) :
    NutritionProfileRepository {
    override val profile: Flow<NutritionProfile> =
        dao.observeProfile(LOCAL_USER_ID).map { it?.toProfile() ?: EmptyProfile }

    override val overrides: Flow<Collection<NutrientZoneOverride>> =
        dao.observeOverrides(LOCAL_USER_ID).map { overrides -> overrides.map { it.toOverride() } }

    override suspend fun saveProfile(profile: NutritionProfile) {
        dao.saveProfile(profile.toEntity())
    }

    override suspend fun saveOverride(override: NutrientZoneOverride) {
        dao.saveOverride(override.toEntity())
    }

    override suspend fun replaceOverrides(overrides: Collection<NutrientZoneOverride>) {
        dao.replaceOverrides(userId = LOCAL_USER_ID, overrides = overrides.map { it.toEntity() })
    }

    override suspend fun deleteOverride(nutrient: Nutrient) {
        dao.deleteOverride(userId = LOCAL_USER_ID, nutrient = nutrient)
    }

    private companion object {
        val EmptyProfile = NutritionProfile(
            weightKg = null,
            heightCm = null,
            ageYears = null,
            sex = null,
            sportDays = emptySet(),
            goal = NutritionGoal.Maintain,
            sendToHealthConnect = false,
        )
    }
}

/** Reads this stored profile and creates its [NutritionProfile]. */
private fun NutritionProfileEntity.toProfile() = NutritionProfile(
    weightKg = weightKg,
    heightCm = heightCm,
    ageYears = ageYears,
    sex = sex,
    sportDays = sportDays,
    goal = goal,
    sendToHealthConnect = sendToHealthConnect,
    weightUpdatedAt = weightUpdatedAt,
    weightFromHealth = weightFromHealth,
    mealFrom = mealFrom?.let { LocalTime.ofSecondOfDay(it.toLong() * SECONDS_PER_MINUTE) },
    mealTo = mealTo?.let { LocalTime.ofSecondOfDay(it.toLong() * SECONDS_PER_MINUTE) },
    sportTiming = sportTiming,
)

/** Reads this profile and creates the row that stores it for the local user. */
private fun NutritionProfile.toEntity() = NutritionProfileEntity(
    userId = LOCAL_USER_ID,
    weightKg = weightKg,
    heightCm = heightCm,
    ageYears = ageYears,
    sex = sex,
    sportDays = sportDays,
    goal = goal,
    sendToHealthConnect = sendToHealthConnect,
    weightUpdatedAt = weightUpdatedAt,
    weightFromHealth = weightFromHealth,
    mealFrom = mealFrom?.let { it.toSecondOfDay() / SECONDS_PER_MINUTE },
    mealTo = mealTo?.let { it.toSecondOfDay() / SECONDS_PER_MINUTE },
    sportTiming = sportTiming,
)

/** Reads this zone set by hand and creates the row that stores it for the local user. */
private fun NutrientZoneOverride.toEntity() = NutrientZoneOverrideEntity(
    userId = LOCAL_USER_ID,
    nutrient = nutrient,
    min = min,
    max = max,
)

/** Reads this stored zone and creates its [NutrientZoneOverride]. */
private fun NutrientZoneOverrideEntity.toOverride() = NutrientZoneOverride(nutrient = nutrient, min = min, max = max)
