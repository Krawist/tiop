package com.tiop.feature.recipes.detail

/**
 * What the recipe page can do.
 *
 * @property onBack Leaves the page.
 * @property onOpenNutrition Opens the nutrition of one portion of the user.
 * @property onFewerPeople Cooks for one person less.
 * @property onMorePeople Cooks for one person more.
 * @property onCook Starts the cooking.
 * @property onKeep Adds a recipe discovered to the user's recipes.
 * @property onAdapt Opens « Adapter avec l'IA ».
 * @property onCollect Opens « Ajouter à une collection ».
 * @property onShare Sends the recipe to a friend as a Tiop file.
 */
internal data class RecipeActions(
    val onBack: () -> Unit,
    val onOpenNutrition: () -> Unit,
    val onFewerPeople: () -> Unit,
    val onMorePeople: () -> Unit,
    val onCook: () -> Unit,
    val onKeep: () -> Unit,
    val onAdapt: () -> Unit,
    val onCollect: () -> Unit,
    val onShare: () -> Unit,
)
