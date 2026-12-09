package com.tiop.feature.settings

import com.tiop.core.data.cauri.CauriStatus
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.TiopStyle

/**
 * What « Réglages » shows; every property is `null` while it loads.
 *
 * @property style The display style the user chose.
 * @property profile The nutrition profile, for the rows « Santé et nutrition » and « Samsung Health ».
 * @property firstName The user's first name; empty when they gave none.
 * @property mealsPerDay How many meals the user eats a day.
 * @property householdSize How many people the user cooks for, themselves included.
 * @property baseCuisine The cooking the user eats most.
 * @property ai The keys and the model of the AI providers.
 * @property exclusions The foods the user never wants in a dish.
 * @property cauri Where the link with Cauri stands.
 * @property channelCount How many YouTube channels the user follows for recipes.
 */
internal data class SettingsUiState(
    val style: TiopStyle?,
    val profile: NutritionProfile?,
    val firstName: String?,
    val mealsPerDay: Int?,
    val householdSize: Int?,
    val baseCuisine: Cuisine?,
    val ai: AiSettings?,
    val exclusions: List<Exclusion>?,
    val cauri: CauriStatus?,
    val channelCount: Int?,
)
