package com.tiop.feature.today

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import java.time.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data object TodayGraph

@Serializable
internal data object TodayRoute

/**
 * « Aujourd'hui », the first tab; [onOpenSettings] opens Réglages, [onCook] the page of a dish to cook, [onLogMeal]
 * « Enregistrer un repas » and [onOpenDay] « Ton bilan du jour ».
 */
fun NavGraphBuilder.todayGraph(
    onOpenSettings: () -> Unit,
    onCook: (String) -> Unit,
    onLogMeal: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
) {
    navigation<TodayGraph>(startDestination = TodayRoute) {
        composable<TodayRoute> {
            TodayRoute(
                navigation = TodayLinks(
                    onOpenSettings = onOpenSettings,
                    onCook = onCook,
                    onLogMeal = onLogMeal,
                    onOpenDay = onOpenDay,
                ),
            )
        }
    }
}
