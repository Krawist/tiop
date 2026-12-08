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
        composable<RecipesRoute> { RecipesScreen() }
    }
}
