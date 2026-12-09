package com.tiop.core.data.nutrition

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutritionFacts
import com.tiop.core.engine.model.Recipe
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Default implementation for [NutritionReader]. */
@Singleton
internal class NutritionReaderImpl @Inject constructor(
    private val dishes: DishRepository,
    private val ingredients: IngredientRepository,
    private val meals: MealRepository,
    private val profiles: NutritionProfileRepository,
    private val rules: NutritionRules,
    private val clock: Clock,
) : NutritionReader {
    override fun dish(dishId: String, userPortions: Double, date: LocalDate): Flow<DishReport?> =
        combine(profiles.profile, rules.needs.needsOn(date)) { profile, needs ->
            dishes.getRecipe(dishId)?.takeIf { !it.dish.userRemoved }?.let { recipe ->
                val facts =
                    factsOf(recipe = recipe, standardPortions = rules.portions.standardPortions(userPortions, date))
                DishReport(
                    name = recipe.dish.name,
                    goal = profile.goal,
                    sportDay = needs.sportDay,
                    nutrition = rules.portion.nutritionOf(
                        facts = facts,
                        zones = needs.zones,
                    ).copy(estimated = needs.estimated),
                    known = facts?.amounts?.get(Nutrient.Energy) != null,
                )
            }
        }

    override fun day(date: LocalDate): Flow<DayReport> {
        val logged = meals.mealsBetween(
            from = date.atStartOfDay(clock.zone).toInstant(),
            to = date.plusDays(1).atStartOfDay(clock.zone).toInstant(),
        )
        return combine(logged, profiles.profile, rules.needs.needsOn(date)) { eaten, profile, needs ->
            val recipes = eaten.map { it.dishId }.distinct().associateWith { dishes.getRecipe(it) }
            val facts = eaten.map { meal ->
                recipes[meal.dishId]?.let { recipe ->
                    factsOf(recipe = recipe, standardPortions = rules.portions.standardPortions(meal.portions, date))
                }
            }
            DayReport(
                meals = eaten.map {
                    DayMeal(dishId = it.dishId, name = recipes[it.dishId]?.dish?.name, portions = it.portions)
                },
                goal = profile.goal,
                sportDay = needs.sportDay,
                // A meal of unknown facts makes the day unknown: the sum would say too little.
                nutrition = rules.portion.nutritionOf(
                    facts = if (facts.any { it == null }) null else rules.dish.sum(facts.filterNotNull()),
                    zones = needs.zones,
                ).copy(estimated = needs.estimated),
                sentAt = eaten.mapNotNull { it.healthSentAt }.maxOrNull(),
            )
        }
    }

    /** Returns the facts of [standardPortions] standard portions of the [recipe], `null` for a dish without lines. */
    private suspend fun factsOf(recipe: Recipe, standardPortions: Double): NutritionFacts? {
        val known = ingredients.getAll(recipe.ingredients.mapNotNull { it.ingredientId }).associateBy { it.id }
        return rules.dish.factsOf(lines = recipe.ingredients, ingredients = known, portions = standardPortions)
    }
}
