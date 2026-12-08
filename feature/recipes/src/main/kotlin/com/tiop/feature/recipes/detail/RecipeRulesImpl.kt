package com.tiop.feature.recipes.detail

import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.meal.PortionRules
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.normalize.LineScaler
import com.tiop.core.engine.nutrition.PortionNutritionRules
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [RecipeRules]. */
@Singleton
internal class RecipeRulesImpl @Inject constructor(
    private val ingredients: IngredientRepository,
    private val portions: PortionRules,
    private val scaler: LineScaler,
    private val nutrition: PortionNutritionRules,
    private val clock: Clock,
) : RecipeRules {
    override suspend fun ingredientsOf(recipe: Recipe): Map<String, Ingredient> =
        ingredients.getAll(recipe.ingredients.mapNotNull { it.ingredientId }).associateBy { it.id }

    override fun detailOf(
        recipe: Recipe,
        ingredients: Map<String, Ingredient>,
        profile: NutritionProfile,
        overrides: Collection<NutrientZoneOverride>,
        household: Household,
    ): RecipeDetail {
        val today = LocalDate.now(clock)
        val portion = portions.mealPortion(
            mealsPerDay = household.mealsPerDay,
            sportDay = today.dayOfWeek in profile.sportDays,
        )
        // The quantities feed the household, each person eating one portion of the user's size.
        val factor = household.people * portion / recipe.dish.servings
        return RecipeDetail(
            name = recipe.dish.name,
            minutes = recipe.dish.prepMinutes,
            keepsDays = recipe.dish.keepsDays,
            photoUrl = recipe.dish.photoUrl,
            videoUrl = recipe.dish.videoUrl,
            kept = emptyList(),
            people = household.people,
            lineFactor = factor,
            lines = recipe.ingredients.map { scaler.scale(text = it.text, factor = factor) },
            steps = recipe.steps,
            nutrition = nutrition.nutritionOf(
                recipe = recipe,
                ingredients = ingredients,
                portions = portion,
                profile = profile,
                overrides = overrides,
            ),
            origin = recipe.origins.firstOrNull(),
        )
    }
}
