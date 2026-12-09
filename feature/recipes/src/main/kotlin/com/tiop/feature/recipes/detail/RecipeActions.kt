package com.tiop.feature.recipes.detail

/**
 * What the recipe page can do.
 *
 * @property onBack Leaves the page.
 * @property onOpenNutrition Opens the nutrition of one portion of the user.
 * @property onOpenProfile Opens « Santé et nutrition », to complete a partial profile.
 * @property onFewerPeople Cooks for one person less.
 * @property onMorePeople Cooks for one person more.
 * @property onCook Starts the cooking.
 * @property onKeep Adds a recipe discovered to the user's recipes.
 * @property onAdapt Opens « Adapter avec l'IA » with a wish chosen on the page, or `null` to choose it in the sheet.
 * @property onCollect Opens « Ajouter à une collection ».
 * @property onShare Opens « Partager la recette ».
 */
internal data class RecipeActions(
    val onBack: () -> Unit,
    val onOpenNutrition: () -> Unit,
    val onOpenProfile: () -> Unit,
    val onFewerPeople: () -> Unit,
    val onMorePeople: () -> Unit,
    val onCook: () -> Unit,
    val onKeep: () -> Unit,
    val onAdapt: (String?) -> Unit,
    val onCollect: () -> Unit,
    val onShare: () -> Unit,
)
