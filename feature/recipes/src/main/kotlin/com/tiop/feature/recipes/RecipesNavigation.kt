package com.tiop.feature.recipes

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.tiop.feature.recipes.cooking.CookingRoute
import com.tiop.feature.recipes.detail.RecipePageLinks
import com.tiop.feature.recipes.detail.RecipeRoute
import com.tiop.feature.recipes.importing.ImportRequest
import com.tiop.feature.recipes.importing.ImportRoute as ImportScreenRoute
import com.tiop.feature.recipes.pantry.PantryRoute
import com.tiop.feature.recipes.sharing.ImportFileRoute as ImportFileScreenRoute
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

/**
 * « Importer une recette ».
 *
 * @property link The page or the video to import; `null` for a photo.
 * @property imageUri The content address of the photo to import; `null` for a link.
 */
@Serializable
internal data class ImportRoute(val link: String? = null, val imageUri: String? = null)

/**
 * « Un partage »: a Tiop file a friend sent.
 *
 * @property uri The content address of the file.
 */
@Serializable
internal data class ImportFileRoute(val uri: String)

/** Opens « Ton frigo », what the user has at hand. */
fun NavController.navigateToPantry() = navigate(PantryRoute)

/** Opens « Un partage » for the Tiop file at [uri], opened or shared from another app. */
fun NavController.navigateToImportFile(uri: String) = navigate(ImportFileRoute(uri = uri))

/** Opens « Importer une recette » for the [request], a link or a photo shared to Tiop or chosen in « Recettes ». */
fun NavController.navigateToImport(request: ImportRequest) =
    navigate(ImportRoute(link = request.link, imageUri = request.imageUri))

@Serializable
internal data class CookingRoute(val dishId: String, val lineFactor: Double, val people: Int)

/**
 * « Recettes », the tab of the recipes, the page of a recipe and its cooking mode, which [navController] opens and
 * leaves. They sit beside the tab rather than in it, so the floating bar hides while they show. [onOpenNutrition]
 * opens the nutrition of one portion of a dish; once a dish is cooked, [onCooked] receives it with the people it was
 * cooked for; [onOpenSettings] opens Réglages when an import needs a key.
 */
fun NavGraphBuilder.recipesGraph(
    navController: NavController,
    onOpenNutrition: (dishId: String) -> Unit,
    onCooked: (dishId: String, people: Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    navigation<RecipesGraph>(startDestination = RecipesRoute) {
        // Until the cooking mode (TIO-19), « cuisiner » opens the recipe page too, where the cooking starts.
        composable<RecipesRoute> {
            RecipesRoute(
                links = RecipesLinks(
                    onOpenRecipe = { navController.navigate(RecipeRoute(dishId = it)) },
                    onCook = { navController.navigate(RecipeRoute(dishId = it)) },
                    onOpenPantry = { navController.navigate(PantryRoute) },
                    onImport = { navController.navigateToImport(it) },
                ),
            )
        }
    }
    // The recipe imported opens in place of the import, so that « Retour » goes back to where the user was.
    composable<ImportRoute> {
        ImportScreenRoute(
            onBack = { navController.popBackStack() },
            onOpenRecipe = { dishId ->
                navController.navigate(RecipeRoute(dishId = dishId)) { popUpTo<ImportRoute> { inclusive = true } }
            },
            onOpenSettings = onOpenSettings,
        )
    }
    composable<ImportFileRoute> { ImportFileScreenRoute(onClose = { navController.popBackStack() }) }
    // « Voir ce que je peux cuisiner » goes back to « Pour toi », where « Avec ce que tu as » is.
    composable<PantryRoute> {
        PantryRoute(onBack = { navController.popBackStack() }, onSeeDishes = { navController.popBackStack() })
    }
    composable<RecipeRoute> { entry ->
        val dishId = entry.toRoute<RecipeRoute>().dishId
        RecipeRoute(
            dishId = dishId,
            links = RecipePageLinks(
                onBack = { navController.popBackStack() },
                onOpenNutrition = { onOpenNutrition(dishId) },
                onCook = { factor, people ->
                    navController.navigate(CookingRoute(dishId = dishId, lineFactor = factor, people = people))
                },
                onOpenRecipe = { navController.navigate(RecipeRoute(dishId = it)) },
                onOpenProfile = onOpenProfile,
            ),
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
