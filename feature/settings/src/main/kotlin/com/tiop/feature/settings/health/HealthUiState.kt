package com.tiop.feature.settings.health

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.nutrition.NeedBasis
import java.time.LocalTime

/**
 * What « Santé et nutrition » shows.
 *
 * @property profile The user's nutrition profile.
 * @property zones Today's good zone of each nutrient; empty while the profile is partial.
 * @property basis The figures today's needs are computed from; `null` while the profile is partial.
 * @property adjusted The nutrients whose zone the user set by hand, under the Custom goal only.
 * @property sentToday When a meal was last sent to Samsung Health today; `null` when none was today.
 */
internal data class HealthUiState(
    val profile: NutritionProfile,
    val zones: Map<Nutrient, NutrientZone>,
    val basis: NeedBasis?,
    val adjusted: Set<Nutrient>,
    val sentToday: LocalTime?,
)
