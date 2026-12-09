package com.tiop

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tiop.core.design.component.BottomBarTab
import com.tiop.core.design.component.TabIcons
import com.tiop.core.design.component.TiopAddFab
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopBottomBar
import com.tiop.core.design.theme.TiopTheme
import com.tiop.feature.history.HistoryGraph
import com.tiop.feature.history.historyGraph
import com.tiop.feature.history.navigateToAnswerExpense
import com.tiop.feature.history.navigateToLogMeal
import com.tiop.feature.nutrition.navigateToDaySummary
import com.tiop.feature.nutrition.navigateToDishNutrition
import com.tiop.feature.nutrition.nutritionPages
import com.tiop.feature.onboarding.OnboardingGraph
import com.tiop.feature.onboarding.onboardingGraph
import com.tiop.feature.places.PlacesGraph
import com.tiop.feature.places.placesGraph
import com.tiop.feature.recipes.RecipesGraph
import com.tiop.feature.recipes.navigateToImport
import com.tiop.feature.recipes.navigateToImportFile
import com.tiop.feature.recipes.navigateToRecipe
import com.tiop.feature.recipes.recipesGraph
import com.tiop.feature.settings.navigateToHealthSettings
import com.tiop.feature.settings.navigateToSettings
import com.tiop.feature.settings.settingsGraph
import com.tiop.feature.today.TodayDestinations
import com.tiop.feature.today.TodayGraph
import com.tiop.feature.today.navigateToMorning
import com.tiop.feature.today.reminder.ReminderTarget
import com.tiop.feature.today.todayGraph
import io.github.krawist.design.component.AnimatedPresence
import io.github.krawist.design.glass.GlassScreen

/**
 * Root of the app: « Bienvenue » on first launch, then the four tabs under the floating bottom bar. Nothing is shown
 * while the preferences load, for a few milliseconds: the window shows the white background.
 */
@Composable
internal fun TiopApp(
    uiState: MainUiState,
    onOnboardingCompleted: () -> Unit,
    opening: AppOpening,
    onOpened: () -> Unit,
) {
    if (uiState is MainUiState.Ready) {
        val navController = rememberNavController()
        TiopNavHost(
            onboardingCompleted = uiState.onboardingCompleted,
            onOnboardingCompleted = onOnboardingCompleted,
            navController = navController,
        )
        // A reminder opens its screen once Tiop is set up; « Bienvenue » comes first otherwise.
        LaunchedEffect(opening) {
            if (uiState.onboardingCompleted && opening != AppOpening(reminder = null, shared = null, file = null)) {
                opening.reminder?.let { navController.openReminder(it) }
                opening.shared?.let { navController.navigateToImport(it) }
                opening.file?.let { navController.navigateToImportFile(it) }
                onOpened()
            }
        }
    }
}

/** Opens the screen a reminder notification asks for: the morning question, today, a recipe or a meal to log. */
private fun NavHostController.openReminder(target: ReminderTarget) {
    when (target) {
        ReminderTarget.Morning -> navigateToMorning()
        ReminderTarget.Today -> navigate(TodayGraph) { popUpTo(graph.id) { inclusive = true } }
        is ReminderTarget.Recipe -> navigateToRecipe(target.dishId)
        ReminderTarget.LogMeal -> navigateToLogMeal()
    }
}

// The tabs of the bottom bar, in order, by the route of their graph.
private val TabRoutes = listOf(TodayGraph, RecipesGraph, PlacesGraph, HistoryGraph)

@Composable
private fun TiopNavHost(
    onboardingCompleted: Boolean,
    onOnboardingCompleted: () -> Unit,
    navController: NavHostController,
) {
    // Chosen once: a new start destination would rebuild the graph under the back stack when the onboarding completes.
    val startDestination = remember { if (onboardingCompleted) TodayGraph else OnboardingGraph }
    val motion = TiopTheme.motion
    var adding by rememberSaveable { mutableStateOf(AddSheet.None) }
    QuickAddSheets(sheet = adding, onSheet = { adding = it }, navController = navController)
    GlassScreen(
        // Drawn once behind every screen, which are transparent: the backdrop of the Glass style, the quiet foods in
        // Classic.
        background = { TiopBackdrop(doodles = true) },
        overlay = { TabsOverlay(navController = navController, onAdd = { adding = AddSheet.Menu }) },
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { if (betweenTabs()) motion.tabEnter() else motion.screenEnter() },
            exitTransition = { if (betweenTabs()) motion.tabExit() else motion.screenExit() },
            popEnterTransition = { if (betweenTabs()) motion.tabEnter() else motion.screenPopEnter() },
            popExitTransition = { if (betweenTabs()) motion.tabExit() else motion.screenPopExit() },
        ) {
            tiopGraphs(
                navController = navController,
                onOnboardingCompleted = onOnboardingCompleted,
                onAdd = { adding = AddSheet.Menu },
            )
        }
    }
}

// Every feature's graph; the features reach each other through these callbacks only. [onAdd] opens « Ajouter ».
private fun NavGraphBuilder.tiopGraphs(
    navController: NavHostController,
    onOnboardingCompleted: () -> Unit,
    onAdd: () -> Unit,
) {
    onboardingGraph(
        onCompleted = {
            onOnboardingCompleted()
            navController.navigate(TodayGraph) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        },
    )
    todayGraph(
        navController = navController,
        destinations = TodayDestinations(
            onOpenSettings = { navController.navigateToSettings() },
            onCook = { navController.navigateToRecipe(it) },
            onLogMeal = { navController.navigateToLogMeal() },
            onOpenDay = { navController.navigateToDaySummary(it) },
            onAnswerExpense = { expenseId, priceFcfa, placeId ->
                navController.navigateToAnswerExpense(expenseId = expenseId, priceFcfa = priceFcfa, placeId = placeId)
            },
            onOpenNutrient = { date, nutrient -> navController.navigateToDaySummary(date = date, nutrient = nutrient) },
            onOpenRecipes = { navController.navigateToTab(RecipesGraph) },
            onOpenMap = { navController.navigateToTab(PlacesGraph) },
            onOpenWeek = { navController.navigateToTab(HistoryGraph) },
        ),
    )
    recipesGraph(
        navController = navController,
        onOpenNutrition = { navController.navigateToDishNutrition(it) },
        onCooked = { dishId, people -> navController.navigateToLogMeal(dishId = dishId, cookedPortions = people) },
        onOpenSettings = { navController.navigateToSettings() },
        onOpenProfile = { navController.navigateToHealthSettings() },
    )
    placesGraph(navController = navController, onLogMeal = { navController.navigateToLogMeal(placeId = it) })
    historyGraph(
        navController = navController,
        onAdd = onAdd,
        onOpenNutrition = { dishId, portions -> navController.navigateToDishNutrition(dishId, portions) },
        onOpenDay = { navController.navigateToDaySummary(it) },
    )
    settingsGraph(navController = navController)
    nutritionPages(navController = navController, onChangeGoal = { navController.navigateToHealthSettings() })
}

// The bottom bar with its « + », which [onAdd] opens, only on the tabs: it goes down on « Bienvenue » and on Réglages.
@Composable
private fun BoxScope.TabsOverlay(navController: NavHostController, onAdd: () -> Unit) {
    val destination = navController.currentBackStackEntryAsState().value?.destination
    val selectedTab = TabRoutes.indexOfFirst { route -> destination?.isIn(route) == true }
    val motion = TiopTheme.motion
    AnimatedPresence(
        value = selectedTab.takeIf { it >= 0 },
        enter = motion.barEnter(),
        exit = motion.barExit(),
        modifier = Modifier.align(Alignment.BottomCenter),
    ) { tab ->
        TiopBottomBar(
            tabs = listOf(
                BottomBarTab(icon = TabIcons.Today, label = stringResource(R.string.tab_today)),
                BottomBarTab(icon = TabIcons.Recipes, label = stringResource(R.string.tab_recipes)),
                BottomBarTab(icon = TabIcons.Places, label = stringResource(R.string.tab_places)),
                BottomBarTab(icon = TabIcons.History, label = stringResource(R.string.tab_history)),
            ),
            selectedTab = tab,
            onTabSelected = { index -> navController.navigateToTab(TabRoutes[index]) },
            action = { TiopAddFab(contentDescription = stringResource(R.string.add_title), onClick = onAdd) },
        )
    }
}

// Whether the navigation goes from a tab to another: tabs fade, side by side, instead of sliding.
private fun AnimatedContentTransitionScope<NavBackStackEntry>.betweenTabs() =
    initialState.destination.isTab() && targetState.destination.isTab()

/** Whether this destination belongs to one of the tabs. */
private fun NavDestination.isTab() = TabRoutes.any { isIn(it) }

/** Whether this destination belongs to the graph of [route]. */
private fun NavDestination.isIn(route: Any) = hierarchy.any { it.hasRoute(route::class) }

// Aujourd'hui stays at the bottom of the back stack: back from another tab returns to it, then leaves the app. Each tab
// keeps its own state when the user switches between them. It pops up to Aujourd'hui's screen, not to its graph entry:
// popping to the graph would remove the screen and leave nothing to go back to.
private fun NavHostController.navigateToTab(route: Any) {
    val todayScreen = (graph.findNode<TodayGraph>() as NavGraph).findStartDestination()
    navigate(route) {
        popUpTo(todayScreen.id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
