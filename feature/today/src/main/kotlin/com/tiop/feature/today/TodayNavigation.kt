package com.tiop.feature.today

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.today.morning.MorningRoute
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data object TodayGraph

@Serializable
internal data object TodayRoute

@Serializable
internal data object MorningRoute

/** Opens « Question du matin ». */
fun NavController.navigateToMorning() = navigate(MorningRoute)

/**
 * « Aujourd'hui », the first tab, and « Question du matin » beside it, which [navController] leaves; [onCook] opens
 * the page of a dish to cook, [onLogMeal] « Enregistrer un repas » and [onOpenDay] « Ton bilan du jour ».
 */
fun NavGraphBuilder.todayGraph(
    navController: NavController,
    onCook: (String) -> Unit,
    onLogMeal: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
) {
    navigation<TodayGraph>(startDestination = TodayRoute) {
        composable<TodayRoute> {
            TodayRoute(
                navigation = TodayLinks(
                    onCook = onCook,
                    onLogMeal = onLogMeal,
                    onOpenDay = onOpenDay,
                ),
            )
        }
    }
    composable<MorningRoute> { MorningRoute(onDone = { navController.popBackStack() }) }
}
