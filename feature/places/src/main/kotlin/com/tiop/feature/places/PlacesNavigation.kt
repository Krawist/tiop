package com.tiop.feature.places

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.places.detail.PlaceDetailRoute
import kotlinx.serialization.Serializable

@Serializable
data object PlacesGraph

@Serializable
internal data object PlacesRoute

/**
 * « Fiche d'un lieu ».
 *
 * @property placeId The place shown.
 */
@Serializable
internal data class PlaceRoute(val placeId: String)

/** Opens « Fiche d'un lieu » of the place [placeId]. */
fun NavController.navigateToPlace(placeId: String) = navigate(PlaceRoute(placeId = placeId))

/**
 * « Carte », the tab of the places where the user eats, and « Fiche d'un lieu » beside it, so that the floating bar
 * hides there; [navController] moves between them, [onLogMeal] notes a meal bought at a place.
 */
fun NavGraphBuilder.placesGraph(navController: NavController, onLogMeal: (placeId: String) -> Unit) {
    navigation<PlacesGraph>(startDestination = PlacesRoute) {
        composable<PlacesRoute> { PlacesRoute(onOpenPlace = { navController.navigate(PlaceRoute(placeId = it)) }) }
    }
    composable<PlaceRoute> { PlaceDetailRoute(onBack = { navController.popBackStack() }, onLogMeal = onLogMeal) }
}
