package com.tiop.feature.nutrition

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tiop.core.engine.model.Nutrient
import com.tiop.feature.nutrition.day.DaySummaryLinks
import com.tiop.feature.nutrition.day.DaySummaryRoute
import com.tiop.feature.nutrition.dish.DishNutritionRoute
import java.time.LocalDate
import kotlinx.serialization.Serializable

/**
 * The nutrition of one dish.
 *
 * @property dishId The dish.
 * @property portions The usual portions of the user shown first, such as the portion of a meal eaten.
 */
@Serializable
internal data class DishNutritionRoute(val dishId: String, val portions: Double)

/**
 * « Ton bilan du jour ».
 *
 * @property date The day, as an ISO date such as « 2026-12-08 ».
 * @property nutrient The name of the [Nutrient] whose sheet opens over the day at once; `null` for none.
 */
@Serializable
internal data class DaySummaryRoute(val date: String, val nutrient: String? = null)

/** Opens « Ton bilan du jour » of the [date], with the sheet of the [nutrient] open over it when one is given. */
fun NavController.navigateToDaySummary(date: LocalDate, nutrient: Nutrient? = null) =
    navigate(DaySummaryRoute(date = date.toString(), nutrient = nutrient?.name))

/** Opens the nutrition of the dish [dishId] at [portions] usual portions of the user. */
fun NavController.navigateToDishNutrition(dishId: String, portions: Double = 1.0) =
    navigate(DishNutritionRoute(dishId = dishId, portions = portions))

/**
 * The nutrition pages, which [navController] leaves; [onChangeGoal] opens where the goal is set. They are not a tab,
 * so the floating bar hides while they show.
 */
fun NavGraphBuilder.nutritionPages(navController: NavController, onChangeGoal: () -> Unit) {
    composable<DishNutritionRoute> {
        DishNutritionRoute(onBack = { navController.popBackStack() }, onChangeGoal = onChangeGoal)
    }
    composable<DaySummaryRoute> {
        DaySummaryRoute(
            links = DaySummaryLinks(
                onBack = { navController.popBackStack() },
                onChangeGoal = onChangeGoal,
                onOpenDish = { dishId, portions -> navController.navigateToDishNutrition(dishId, portions) },
            ),
        )
    }
}
