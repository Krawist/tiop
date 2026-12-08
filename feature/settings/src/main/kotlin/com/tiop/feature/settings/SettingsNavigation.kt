package com.tiop.feature.settings

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object SettingsGraph

@Serializable
internal data object SettingsRoute

/** Opens Réglages. */
fun NavController.navigateToSettings() = navigate(SettingsGraph)

/** « Réglages »: for now, the display style. [onBack] leaves it. */
fun NavGraphBuilder.settingsGraph(onBack: () -> Unit) {
    navigation<SettingsGraph>(startDestination = SettingsRoute) {
        composable<SettingsRoute> { SettingsRoute(onBack = onBack) }
    }
}
