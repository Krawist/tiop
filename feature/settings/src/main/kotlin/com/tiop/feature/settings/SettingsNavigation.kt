package com.tiop.feature.settings

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.tiop.feature.settings.exclusions.ExclusionsRoute as ExclusionsScreenRoute
import com.tiop.feature.settings.health.HealthRoute
import com.tiop.feature.settings.reminders.RemindersRoute as RemindersScreenRoute
import com.tiop.feature.settings.sources.SourcesRoute as SourcesScreenRoute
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

@Serializable
internal data object SourcesRoute

/** Opens « Santé et nutrition », where the profile and the goal are set. */
fun NavController.navigateToHealthSettings() = navigate(HealthRoute)

/**
 * « Réglages », the last tab, and the pages it opens, which sit beside the tab so that the floating bar hides there;
 * [navController] moves between them.
 */
fun NavGraphBuilder.settingsGraph(navController: NavController) {
    navigation<SettingsGraph>(startDestination = SettingsRoute) {
        composable<SettingsRoute> {
            SettingsRoute(
                links = SettingsLinks(
                    onOpenHealth = { navController.navigate(HealthRoute) },
                    onOpenExclusions = { navController.navigate(ExclusionsRoute) },
                    onOpenReminders = { navController.navigate(RemindersRoute) },
                    onOpenSources = { navController.navigate(SourcesRoute) },
                ),
            )
        }
    }
    composable<SourcesRoute> { SourcesScreenRoute(onBack = { navController.popBackStack() }) }
    composable<RemindersRoute> { RemindersScreenRoute(onBack = { navController.popBackStack() }) }
    composable<ExclusionsRoute> { ExclusionsScreenRoute(onBack = { navController.popBackStack() }) }
    composable<HealthRoute> { HealthRoute(onBack = { navController.popBackStack() }) }
}
