package com.tiop.feature.recipes.detail

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Recipe

/** The calculations of the recipe page: the user's portion, the quantities for the people chosen, the nutrition. */
internal interface RecipeRules {
    /** Returns the ingredients of the table that the lines of the [recipe] are matched to, by identifier. */
    suspend fun ingredientsOf(recipe: Recipe): Map<String, Ingredient>

    /**
     * Reads the [recipe], with its [ingredients], and creates its [RecipeDetail] for the [household] and the user's
     * [profile]: the quantities for the people of the household, the nutrition of one portion of the user against
     * the zones of today, set by hand in [overrides] under a custom goal. It names no group of foods kept out.
     */
    fun detailOf(
        recipe: Recipe,
        ingredients: Map<String, Ingredient>,
        profile: NutritionProfile,
        overrides: Collection<NutrientZoneOverride>,
        household: Household,
    ): RecipeDetail
}
