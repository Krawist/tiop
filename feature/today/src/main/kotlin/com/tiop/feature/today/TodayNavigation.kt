package com.tiop.feature.today

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.today.morning.MorningRoute
import com.tiop.feature.today.plan.PlanRoute
import com.tiop.feature.today.shopping.ShoppingRoute as ShoppingScreenRoute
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
 * « Aujourd'hui », the first tab, and the pages it opens beside it, which [navController] moves between and leaves;
 * [destinations] opens the pages of the other features.
 */
fun NavGraphBuilder.todayGraph(navController: NavController, destinations: TodayDestinations) {
    navigation<TodayGraph>(startDestination = TodayRoute) {
        composable<TodayRoute> {
            TodayRoute(
                navigation = TodayLinks(
                    onOpenSettings = destinations.onOpenSettings,
                    onCook = destinations.onCook,
                    onLogMeal = destinations.onLogMeal,
                    onOpenDay = destinations.onOpenDay,
                    onAnswer = { destinations.onAnswerExpense(it.expenseId, it.amountFcfa, it.placeId) },
                    onOpenPlan = { navController.navigate(WeekPlanRoute) },
                    onOpenNutrient = destinations.onOpenNutrient,
                    onOpenRecipes = destinations.onOpenRecipes,
                    onOpenMap = destinations.onOpenMap,
                    onOpenWeek = destinations.onOpenWeek,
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
