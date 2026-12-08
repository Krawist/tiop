package com.tiop.feature.today

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.today.morning.MorningRoute
import com.tiop.feature.today.plan.PlanRoute
import com.tiop.feature.today.shopping.ShoppingRoute as ShoppingScreenRoute
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data object TodayGraph

@Serializable
internal data object TodayRoute

@Serializable
internal data object MorningRoute

@Serializable
internal data object WeekPlanRoute

@Serializable
internal data object ShoppingRoute

/** Opens « Question du matin ». */
fun NavController.navigateToMorning() = navigate(MorningRoute)

/**
 * « Aujourd'hui », the first tab, and « Question du matin » beside it, which [navController] leaves; [onCook] opens
 * the page of a dish to cook, [onLogMeal] « Enregistrer un repas », [onOpenDay] « Ton bilan du jour » and
 * [onAnswerExpense] « Enregistrer un repas » for an expense of Cauri, with its price and its place when known.
 */
fun NavGraphBuilder.todayGraph(
    navController: NavController,
    onCook: (String) -> Unit,
    onLogMeal: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    onAnswerExpense: (expenseId: String, priceFcfa: Int, placeId: String?) -> Unit,
) {
    navigation<TodayGraph>(startDestination = TodayRoute) {
        composable<TodayRoute> {
            TodayRoute(
                navigation = TodayLinks(
                    onCook = onCook,
                    onLogMeal = onLogMeal,
                    onOpenDay = onOpenDay,
                    onAnswer = { onAnswerExpense(it.expenseId, it.amountFcfa, it.placeId) },
                    onOpenPlan = { navController.navigate(WeekPlanRoute) },
                ),
            )
        }
    }
    composable<MorningRoute> { MorningRoute(onDone = { navController.popBackStack() }) }
    composable<WeekPlanRoute> {
        PlanRoute(onBack = { navController.popBackStack() }, onOpenShopping = { navController.navigate(ShoppingRoute) })
    }
    composable<ShoppingRoute> { ShoppingScreenRoute(onBack = { navController.popBackStack() }) }
}
