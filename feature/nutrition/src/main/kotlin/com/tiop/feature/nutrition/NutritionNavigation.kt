package com.tiop.feature.nutrition

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.tiop.feature.nutrition.dish.DishNutritionRoute
import kotlinx.serialization.Serializable

/**
 * The nutrition of one dish.
 *
 * @property dishId The dish.
 * @property portions The usual portions of the user shown first, such as the portion of a meal eaten.
 */
@Serializable
internal data class DishNutritionRoute(val dishId: String, val portions: Double)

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
}
