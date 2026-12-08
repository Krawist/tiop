package com.tiop.feature.recipes.detail

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.nutrition.DailyNeeds
import com.tiop.core.engine.nutrition.DishNutrition
import com.tiop.core.engine.nutrition.NutrientStatuses
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [PortionNutritionRules]. */
@Singleton
internal class PortionNutritionRulesImpl @Inject constructor(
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
    ): PortionNutrition {
        val amounts = nutrition.factsOf(lines = recipe.ingredients, ingredients = ingredients, portions = portions)
            ?.amounts
            .orEmpty()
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
