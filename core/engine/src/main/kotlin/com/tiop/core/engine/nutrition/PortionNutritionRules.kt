package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionFacts
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Recipe

/** What a portion of a dish, or the meals of a day, bring to the user's day. */
interface PortionNutritionRules {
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

    /**
     * Reads the [facts] of what was eaten, such as the meals of a day, and creates their [PortionNutrition] against
     * the zones of the user's [profile] today, set by hand in [overrides] under a custom goal. Unknown facts give
     * unknown amounts.
     */
    fun nutritionOf(
        facts: NutritionFacts?,
        profile: NutritionProfile,
        overrides: Collection<NutrientZoneOverride>,
    ): PortionNutrition
}
