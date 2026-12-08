package com.tiop.feature.history

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.history.logmeal.LogMealRoute
import kotlinx.serialization.Serializable

@Serializable
data object HistoryGraph

@Serializable
internal data object HistoryRoute

/**
 * « Enregistrer un repas ».
 *
 * @property dishId The dish just cooked, which Tiop asks about first; `null` when the meal was not cooked in Tiop.
 * @property cookedPortions The usual portions cooked; 0 when the meal was not cooked in Tiop.
 */
@Serializable
internal data class LogMealRoute(val dishId: String? = null, val cookedPortions: Int = 0)

/** Opens « Enregistrer un repas », for the dish [dishId] just cooked in [cookedPortions] portions when given. */
fun NavController.navigateToLogMeal(dishId: String? = null, cookedPortions: Int = 0) =
    navigate(LogMealRoute(dishId = dishId, cookedPortions = cookedPortions))

/**
 * « Historique », the tab of the meals of the past days, and « Enregistrer un repas », which [navController] opens and
 * leaves. The meal screen sits beside the tab, so the floating bar hides while it shows. [onOpenNutrition] opens the
 * nutrition of a meal eaten, with its dish and portion.
 */
fun NavGraphBuilder.historyGraph(
    navController: NavController,
    onOpenNutrition: (dishId: String, portions: Double) -> Unit,
) {
    navigation<HistoryGraph>(startDestination = HistoryRoute) {
        composable<HistoryRoute> {
            HistoryRoute(onAddMeal = { navController.navigateToLogMeal() }, onOpenNutrition = onOpenNutrition)
        }
    }
    // « Ton bilan du jour » (TIO-39) will follow the meal recorded; until then the screen closes.
    composable<LogMealRoute> {
        LogMealRoute(onClose = { navController.popBackStack() }, onSaved = { navController.popBackStack() })
    }
}
