package com.tiop.feature.history

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.history.done.MealDoneRoute as MealDoneScreenRoute
import com.tiop.feature.history.logmeal.LogMealLinks
import com.tiop.feature.history.logmeal.LogMealRoute
import com.tiop.feature.history.scan.ScanRoute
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
 * @property placeId The place the meal was bought at, when noted from its page or an expense; `null` otherwise.
 * @property expenseId The expense of Cauri the meal answers « C'était quoi ? » for; `null` for none.
 * @property priceFcfa What the meal cost, from that expense; 0 when unknown.
 */
@Serializable
internal data class LogMealRoute(
    val dishId: String? = null,
    val cookedPortions: Int = 0,
    val placeId: String? = null,
    val expenseId: String? = null,
    val priceFcfa: Int = 0,
    val photo: Boolean = false,
)

@Serializable
internal data object ScanRoute

/**
 * « Bien joué », after a meal is logged.
 *
 * @property dishId The dish eaten; `null` when the screen did not know it.
 */
@Serializable
internal data class MealDoneRoute(val dishId: String? = null)

// The key the dish of a scanned product goes back under, in the saved state of « Enregistrer un repas ».
private const val SCANNED_DISH_KEY = "scannedDishId"

/**
 * Opens « Enregistrer un repas », for the dish [dishId] just cooked in [cookedPortions] portions when given, or for a
 * meal bought at the place [placeId].
 */
fun NavController.navigateToLogMeal(dishId: String? = null, cookedPortions: Int = 0, placeId: String? = null) =
    navigate(LogMealRoute(dishId = dishId, cookedPortions = cookedPortions, placeId = placeId))

/** Opens « Enregistrer un repas » with the camera, to take the photo of the plate first. */
fun NavController.navigateToPlatePhoto() = navigate(LogMealRoute(photo = true))

/**
 * Opens « Enregistrer un repas » for the expense [expenseId] of Cauri, a meal bought for [priceFcfa] CFA francs, at the
 * place [placeId] when Tiop knows it; the meal saved answers « C'était quoi ? ».
 */
fun NavController.navigateToAnswerExpense(expenseId: String, priceFcfa: Int, placeId: String?) =
    navigate(LogMealRoute(placeId = placeId, expenseId = expenseId, priceFcfa = priceFcfa))

/**
 * « Historique », the tab of the meals of the past days, and « Enregistrer un repas », which [navController] opens and
 * leaves. The meal screen sits beside the tab, so the floating bar hides while it shows. Its « + » calls [onAdd], the
 * sheet « Ajouter » of the app. [onOpenNutrition] opens the
 * nutrition of a meal eaten, with its dish and portion; [onOpenDay] opens the summary of a day, also once a meal is
 * recorded, in place of « Enregistrer un repas ».
 */
fun NavGraphBuilder.historyGraph(
    navController: NavController,
    onAdd: () -> Unit,
    onOpenNutrition: (dishId: String, portions: Double) -> Unit,
    onOpenDay: (LocalDate) -> Unit,
) {
    navigation<HistoryGraph>(startDestination = HistoryRoute) {
        composable<HistoryRoute> {
            HistoryRoute(
                links = HistoryLinks(
                    onAddMeal = onAdd,
                    onOpenNutrition = onOpenNutrition,
                    onOpenDay = onOpenDay,
                ),
            )
        }
    }
    composable<LogMealRoute> { entry ->
        // The dish of a packaged food scanned comes back in the saved state of this screen's entry.
        val scanned by entry.savedStateHandle.getStateFlow<String?>(
            SCANNED_DISH_KEY,
            null,
        ).collectAsStateWithLifecycle()
        LogMealRoute(
            links = LogMealLinks(
                onClose = { navController.popBackStack() },
                // A meal is recorded at the time it is saved, so its day is today.
                onSaved = { dishId ->
                    navController.popBackStack()
                    navController.navigate(MealDoneRoute(dishId = dishId))
                },
                onScan = { navController.navigate(ScanRoute) },
                onScannedTaken = { entry.savedStateHandle[SCANNED_DISH_KEY] = null },
            ),
            scannedDishId = scanned,
        )
    }
    composable<MealDoneRoute> {
        MealDoneScreenRoute(
            onOpenDay = {
                navController.popBackStack()
                onOpenDay(LocalDate.now())
            },
            onClose = { navController.popBackStack() },
        )
    }
    // The dish of the product goes back to « Enregistrer un repas », which waits for it in its saved state.
    composable<ScanRoute> {
        ScanRoute(
            onDish = { dishId ->
                navController.previousBackStackEntry?.savedStateHandle?.set(SCANNED_DISH_KEY, dishId)
                navController.popBackStack()
            },
            onClose = { navController.popBackStack() },
        )
    }
}
