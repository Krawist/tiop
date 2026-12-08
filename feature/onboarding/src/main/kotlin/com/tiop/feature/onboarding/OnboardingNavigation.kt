package com.tiop.feature.onboarding

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingGraph

@Serializable
internal data object WelcomeRoute

/** « Bienvenue », shown on first launch; [onCompleted] once the user starts. */
fun NavGraphBuilder.onboardingGraph(onCompleted: () -> Unit) {
    navigation<OnboardingGraph>(startDestination = WelcomeRoute) {
        composable<WelcomeRoute> { WelcomeScreen(onStart = onCompleted) }
    }
}
