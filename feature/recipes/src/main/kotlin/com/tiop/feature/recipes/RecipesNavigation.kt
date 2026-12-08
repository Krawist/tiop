package com.tiop.feature.recipes

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.tiop.feature.recipes.cooking.CookingRoute
import com.tiop.feature.recipes.detail.RecipeRoute
import com.tiop.feature.recipes.pantry.PantryRoute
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

/** Opens the page of the recipe of the dish [dishId]. */
fun NavController.navigateToRecipe(dishId: String) = navigate(RecipeRoute(dishId = dishId))

/**
 * The cooking mode of one recipe.
 *
 * @property dishId The dish cooked.
 * @property lineFactor What the recipe's quantities are multiplied by, as on the recipe page.
 * @property people How many people the dish is cooked for, in usual portions.
 */
@Serializable
internal data object PantryRoute

@Serializable
internal data class CookingRoute(val dishId: String, val lineFactor: Double, val people: Int)

/**
 * « Recettes », the tab of the recipes, the page of a recipe and its cooking mode, which [navController] opens and
 * leaves. They sit beside the tab rather than in it, so the floating bar hides while they show. [onOpenNutrition]
 * opens the nutrition of one portion of a dish; once a dish is cooked, [onCooked] receives it with the people it was
 * cooked for.
 */
fun NavGraphBuilder.recipesGraph(
    navController: NavController,
    onOpenNutrition: (dishId: String) -> Unit,
    onCooked: (dishId: String, people: Int) -> Unit,
) {
    navigation<RecipesGraph>(startDestination = RecipesRoute) {
        // Until the cooking mode (TIO-19), « cuisiner » opens the recipe page too, where the cooking starts.
        composable<RecipesRoute> {
            RecipesRoute(
                onOpenRecipe = { navController.navigate(RecipeRoute(dishId = it)) },
                onCook = { navController.navigate(RecipeRoute(dishId = it)) },
                onOpenPantry = { navController.navigate(PantryRoute) },
            )
        }
    }
    // « Voir ce que je peux cuisiner » goes back to « Pour toi », where « Avec ce que tu as » is.
    composable<PantryRoute> {
        PantryRoute(onBack = { navController.popBackStack() }, onSeeDishes = { navController.popBackStack() })
    }
    composable<RecipeRoute> { entry ->
        val dishId = entry.toRoute<RecipeRoute>().dishId
        RecipeRoute(
            onBack = { navController.popBackStack() },
            onOpenNutrition = { onOpenNutrition(dishId) },
            onCook = { factor, people ->
                navController.navigate(CookingRoute(dishId = dishId, lineFactor = factor, people = people))
            },
        )
    }
    // « J'ai fini » leaves the cooking mode for « Enregistrer un repas », which the app opens.
    composable<CookingRoute> { entry ->
        val route = entry.toRoute<CookingRoute>()
        CookingRoute(
            onLeave = { navController.popBackStack() },
            onFinished = {
                navController.popBackStack()
                onCooked(route.dishId, route.people)
            },
        )
    }
}
