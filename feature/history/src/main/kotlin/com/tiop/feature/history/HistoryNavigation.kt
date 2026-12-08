package com.tiop.feature.history

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.history.logmeal.LogMealRoute
import java.time.LocalDate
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
 * @property placeId The place the meal was bought at, when noted from its page; `null` otherwise.
 */
@Serializable
internal data class LogMealRoute(val dishId: String? = null, val cookedPortions: Int = 0, val placeId: String? = null)

/**
 * Opens « Enregistrer un repas », for the dish [dishId] just cooked in [cookedPortions] portions when given, or for a
 * meal bought at the place [placeId].
 */
fun NavController.navigateToLogMeal(dishId: String? = null, cookedPortions: Int = 0, placeId: String? = null) =
    navigate(LogMealRoute(dishId = dishId, cookedPortions = cookedPortions, placeId = placeId))

/**
 * « Historique », the tab of the meals of the past days, and « Enregistrer un repas », which [navController] opens and
 * leaves. The meal screen sits beside the tab, so the floating bar hides while it shows. [onOpenNutrition] opens the
 * nutrition of a meal eaten, with its dish and portion; [onOpenDay] opens the summary of a day, also once a meal is
 * recorded, in place of « Enregistrer un repas ».
 */
fun NavGraphBuilder.historyGraph(
    navController: NavController,
    onOpenNutrition: (dishId: String, portions: Double) -> Unit,
    onOpenDay: (LocalDate) -> Unit,
) {
    navigation<HistoryGraph>(startDestination = HistoryRoute) {
        composable<HistoryRoute> {
            HistoryRoute(
                links = HistoryLinks(
                    onAddMeal = { navController.navigateToLogMeal() },
                    onOpenNutrition = onOpenNutrition,
                    onOpenDay = onOpenDay,
                ),
            )
        }
    }
    composable<LogMealRoute> {
        LogMealRoute(
            onClose = { navController.popBackStack() },
            // A meal is recorded at the time it is saved, so its day is today.
            onSaved = {
                navController.popBackStack()
                onOpenDay(LocalDate.now())
            },
        )
    }
}
