package com.tiop.feature.recipes.detail

/**
 * What the recipe page opens.
 *
 * @property onBack Leaves the page.
 * @property onOpenNutrition Opens the nutrition of one portion of the user.
 * @property onCook Starts the cooking with the factor of the quantities and the people the dish is for.
 * @property onOpenRecipe Opens a recipe adapted from it.
 * @property onOpenProfile Opens « Santé et nutrition », to complete a partial profile.
 */
internal data class RecipePageLinks(
    val onBack: () -> Unit,
    val onOpenNutrition: () -> Unit,
    val onCook: (factor: Double, people: Int) -> Unit,
    val onOpenRecipe: (String) -> Unit,
    val onOpenProfile: () -> Unit,
)
