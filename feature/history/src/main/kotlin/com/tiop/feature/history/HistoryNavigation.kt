package com.tiop.feature.history

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object HistoryGraph

@Serializable
internal data object HistoryRoute

/** « Historique », the tab of the meals of the past days. */
fun NavGraphBuilder.historyGraph() {
    navigation<HistoryGraph>(startDestination = HistoryRoute) {
        composable<HistoryRoute> { HistoryScreen() }
    }
}
