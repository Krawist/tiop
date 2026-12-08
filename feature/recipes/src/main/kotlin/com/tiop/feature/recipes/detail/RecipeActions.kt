package com.tiop.feature.recipes.detail

/**
 * What the recipe page can do.
 *
 * @property onBack Leaves the page.
 * @property onOpenNutrition Opens the nutrition of one portion of the user.
 * @property onFewerPeople Cooks for one person less.
 * @property onMorePeople Cooks for one person more.
 * @property onCook Starts the cooking.
 */
internal data class RecipeActions(
    val onBack: () -> Unit,
    val onOpenNutrition: () -> Unit,
    val onFewerPeople: () -> Unit,
    val onMorePeople: () -> Unit,
    val onCook: () -> Unit,
)
