package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionFacts
import com.tiop.core.engine.model.Recipe

/** What a portion of a dish, or the meals of a day, bring to the user's day. */
interface PortionNutritionRules {
    /**
     * Reads the [recipe] with its [ingredients] and creates the [PortionNutrition] of [portions] standard portions of
     * it, against the good [zones] of the day.
     */
    fun nutritionOf(
        recipe: Recipe,
        ingredients: Map<String, Ingredient>,
        portions: Double,
        zones: Map<Nutrient, NutrientZone>,
    ): PortionNutrition

    /**
     * Reads the [facts] of what was eaten, such as the meals of a day, and creates their [PortionNutrition] against
     * the good [zones] of the day. Unknown facts give unknown amounts.
     */
    fun nutritionOf(facts: NutritionFacts?, zones: Map<Nutrient, NutrientZone>): PortionNutrition
}
