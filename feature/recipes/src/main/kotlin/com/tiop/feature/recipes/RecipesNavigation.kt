package com.tiop.feature.recipes

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.tiop.feature.recipes.cooking.CookingRoute
import com.tiop.feature.recipes.detail.RecipeRoute
import kotlinx.serialization.Serializable

@Serializable
data object RecipesGraph

@Serializable
internal data object RecipesRoute

/**
 * The page of one recipe.
 *
 * @property dishId The dish shown.
 */
@Serializable
internal data class RecipeRoute(val dishId: String)

/**
 * The cooking mode of one recipe.
 *
 * @property dishId The dish cooked.
 * @property lineFactor What the recipe's quantities are multiplied by, as on the recipe page.
 */
@Serializable
internal data class CookingRoute(val dishId: String, val lineFactor: Double)

/**
 * « Recettes », the tab of the recipes, and the page of a recipe, which [navController] opens and leaves. The page sits
 * beside the tab rather than in it, so the floating bar hides while it shows.
 */
fun NavGraphBuilder.recipesGraph(navController: NavController) {
    navigation<RecipesGraph>(startDestination = RecipesRoute) {
        // Until the cooking mode (TIO-19), « cuisiner » opens the recipe page too, where the cooking starts.
        composable<RecipesRoute> {
            RecipesRoute(
                onOpenRecipe = { navController.navigate(RecipeRoute(dishId = it)) },
                onCook = { navController.navigate(RecipeRoute(dishId = it)) },
            )
        }
    }
    composable<RecipeRoute> { entry ->
        val dishId = entry.toRoute<RecipeRoute>().dishId
        RecipeRoute(
            onBack = { navController.popBackStack() },
            onCook = { factor -> navController.navigate(CookingRoute(dishId = dishId, lineFactor = factor)) },
        )
    }
    // « J'ai fini » goes back to the recipe until « Enregistrer un repas » (TIO-21) takes over.
    composable<CookingRoute> {
        CookingRoute(onLeave = { navController.popBackStack() }, onFinished = { navController.popBackStack() })
    }
}
