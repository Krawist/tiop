package com.tiop.feature.today

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object TodayGraph

@Serializable
internal data object TodayRoute

/**
 * « Aujourd'hui », the first tab; [onOpenSettings] opens Réglages, [onCook] the page of a dish to cook and [onLogMeal]
 * « Enregistrer un repas ».
 */
fun NavGraphBuilder.todayGraph(onOpenSettings: () -> Unit, onCook: (String) -> Unit, onLogMeal: () -> Unit) {
    navigation<TodayGraph>(startDestination = TodayRoute) {
        composable<TodayRoute> {
            TodayRoute(
                navigation = TodayLinks(onOpenSettings = onOpenSettings, onCook = onCook, onLogMeal = onLogMeal),
            )
        }
    }
}
