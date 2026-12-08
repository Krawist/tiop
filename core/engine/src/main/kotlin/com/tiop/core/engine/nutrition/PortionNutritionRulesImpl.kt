package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionFacts
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Recipe
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [PortionNutritionRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class PortionNutritionRulesImpl @Inject constructor(
    private val nutrition: DishNutrition,
    private val needs: DailyNeeds,
    private val statuses: NutrientStatuses,
    private val clock: Clock,
) : PortionNutritionRules {
    override fun nutritionOf(
        recipe: Recipe,
        ingredients: Map<String, Ingredient>,
        portions: Double,
        profile: NutritionProfile,
        overrides: Collection<NutrientZoneOverride>,
    ): PortionNutrition = nutritionOf(
        facts = nutrition.factsOf(lines = recipe.ingredients, ingredients = ingredients, portions = portions),
        profile = profile,
        overrides = overrides,
    )

    override fun nutritionOf(
        facts: NutritionFacts?,
        profile: NutritionProfile,
        overrides: Collection<NutrientZoneOverride>,
    ): PortionNutrition {
        val amounts = facts?.amounts.orEmpty()
        val zones = needs.zones(profile = profile, date = LocalDate.now(clock), overrides = overrides)
        return PortionNutrition(
            amounts = amounts,
            zones = zones,
            statuses = Nutrient.entries.associateWith {
                statuses.statusOf(nutrient = it, amount = amounts[it], zone = zones[it])
            },
        )
    }
}
