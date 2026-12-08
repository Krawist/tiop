package com.tiop.feature.recipes

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object RecipesGraph

@Serializable
internal data object RecipesRoute

/** « Recettes », the tab of the recipes. */
fun NavGraphBuilder.recipesGraph() {
    navigation<RecipesGraph>(startDestination = RecipesRoute) {
        // The recipe page and the cooking mode come with TIO-18 and TIO-19: until then, a dish touched opens nothing.
        composable<RecipesRoute> { RecipesRoute(onOpenRecipe = {}, onCook = {}) }
    }
}
