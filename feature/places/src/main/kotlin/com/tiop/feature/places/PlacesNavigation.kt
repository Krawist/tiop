package com.tiop.feature.places

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object PlacesGraph

@Serializable
internal data object PlacesRoute

/** « Carte », the tab of the places where the user eats. */
fun NavGraphBuilder.placesGraph() {
    navigation<PlacesGraph>(startDestination = PlacesRoute) {
        composable<PlacesRoute> { PlacesScreen() }
    }
}
