package com.tiop.feature.recipes.detail

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Recipe

/** What one portion of a dish brings to the user's day. */
internal interface PortionNutritionRules {
    /**
     * Reads the [recipe] with its [ingredients] and creates the [PortionNutrition] of [portions] standard portions of
     * it, against the zones of the user's [profile] today, set by hand in [overrides] under a custom goal.
     */
    fun nutritionOf(
        recipe: Recipe,
        ingredients: Map<String, Ingredient>,
        portions: Double,
        profile: NutritionProfile,
        overrides: Collection<NutrientZoneOverride>,
    ): PortionNutrition
}
