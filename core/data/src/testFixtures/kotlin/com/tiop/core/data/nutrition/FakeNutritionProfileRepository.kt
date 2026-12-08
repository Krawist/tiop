package com.tiop.core.data.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import kotlinx.coroutines.flow.MutableStateFlow

/** A [NutritionProfileRepository] in memory, starting with an empty profile, for the tests of other modules. */
class FakeNutritionProfileRepository : NutritionProfileRepository {
    override val profile = MutableStateFlow(
        NutritionProfile(
            weightKg = null,
            heightCm = null,
            ageYears = null,
            sex = null,
            sportDays = emptySet(),
            goal = NutritionGoal.Maintain,
            sendToHealthConnect = false,
        ),
    )

    override val overrides = MutableStateFlow<Collection<NutrientZoneOverride>>(emptyList())

    override suspend fun saveProfile(profile: NutritionProfile) {
        this.profile.value = profile
    }

    override suspend fun saveOverride(override: NutrientZoneOverride) {
        overrides.value = overrides.value.filterNot { it.nutrient == override.nutrient } + override
    }

    override suspend fun replaceOverrides(overrides: Collection<NutrientZoneOverride>) {
        this.overrides.value = overrides
    }

    override suspend fun deleteOverride(nutrient: Nutrient) {
        overrides.value = overrides.value.filterNot { it.nutrient == nutrient }
    }
}
