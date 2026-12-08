package com.tiop.feature.today

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object TodayGraph

@Serializable
internal data object TodayRoute

/** « Aujourd'hui », the first tab; [onOpenSettings] opens Réglages. */
fun NavGraphBuilder.todayGraph(onOpenSettings: () -> Unit) {
    navigation<TodayGraph>(startDestination = TodayRoute) {
        composable<TodayRoute> { TodayScreen(onOpenSettings = onOpenSettings) }
    }
}
