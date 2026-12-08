package com.tiop.feature.settings

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.settings.exclusions.ExclusionsRoute as ExclusionsScreenRoute
import com.tiop.feature.settings.health.HealthRoute
import com.tiop.feature.settings.reminders.RemindersRoute as RemindersScreenRoute
import kotlinx.serialization.Serializable

@Serializable
data object SettingsGraph

@Serializable
internal data object SettingsRoute

@Serializable
internal data object HealthRoute

@Serializable
internal data object ExclusionsRoute

@Serializable
internal data object RemindersRoute

/** Opens Réglages. */
fun NavController.navigateToSettings() = navigate(SettingsGraph)

/** Opens « Santé et nutrition », where the profile and the goal are set. */
fun NavController.navigateToHealthSettings() = navigate(HealthRoute)

/** « Réglages » and the pages it opens, which [navController] moves between and leaves. */
fun NavGraphBuilder.settingsGraph(navController: NavController) {
    navigation<SettingsGraph>(startDestination = SettingsRoute) {
        composable<SettingsRoute> {
            SettingsRoute(
                links = SettingsLinks(
                    onBack = { navController.popBackStack() },
                    onOpenHealth = { navController.navigate(HealthRoute) },
                    onOpenExclusions = { navController.navigate(ExclusionsRoute) },
                    onOpenReminders = { navController.navigate(RemindersRoute) },
                ),
            )
        }
        composable<RemindersRoute> { RemindersScreenRoute(onBack = { navController.popBackStack() }) }
        composable<ExclusionsRoute> { ExclusionsScreenRoute(onBack = { navController.popBackStack() }) }
        composable<HealthRoute> { HealthRoute(onBack = { navController.popBackStack() }) }
    }
}
