package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionFacts
import com.tiop.core.engine.model.Recipe
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [PortionNutritionRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class PortionNutritionRulesImpl @Inject constructor(
    private val nutrition: DishNutrition,
    private val statuses: NutrientStatuses,
) : PortionNutritionRules {
    override fun nutritionOf(
        recipe: Recipe,
        ingredients: Map<String, Ingredient>,
        portions: Double,
        zones: Map<Nutrient, NutrientZone>,
    ): PortionNutrition = nutritionOf(
        facts = nutrition.factsOf(lines = recipe.ingredients, ingredients = ingredients, portions = portions),
        zones = zones,
    )

    override fun nutritionOf(facts: NutritionFacts?, zones: Map<Nutrient, NutrientZone>): PortionNutrition {
        val amounts = facts?.amounts.orEmpty()
        return PortionNutrition(
            amounts = amounts,
            zones = zones,
            statuses = Nutrient.entries.associateWith {
                statuses.statusOf(nutrient = it, amount = amounts[it], zone = zones[it])
            },
        )
    }
}
