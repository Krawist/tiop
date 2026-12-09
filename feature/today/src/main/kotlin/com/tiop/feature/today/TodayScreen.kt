package com.tiop.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopIconButton
import com.tiop.core.design.component.TiopNote
import com.tiop.core.design.mascot.MascotReaction
import com.tiop.core.design.mascot.TiopCoachTip
import com.tiop.core.design.mascot.TiopGreeting
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason
import com.tiop.core.engine.tip.NutritionTip
import com.tiop.core.engine.week.DayBalance
import io.github.krawist.design.glass.GlassScreen
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// The mascot of the header in its round, as the mockups size them.
private val HeaderMascotSize = 46.dp
private val HeaderMascotRound = 56.dp

// Tiop sleeps from 22:00 to 6:00.
private val NIGHT_FROM = LocalTime.of(22, 0)
private val NIGHT_UNTIL = LocalTime.of(6, 0)

// The tip of the « + » sits above the floating bar.
private val TipAboveBar = 96.dp

/** « Aujourd'hui » with its view model. */
@Composable
internal fun TodayRoute(
    navigation: TodayLinks,
    viewModel: TodayViewModel = hiltViewModel(),
    tip: TodayTipViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tipShown by tip.shown.collectAsStateWithLifecycle()
    Box {
        TodayScreen(state = state, actions = viewModel, navigation = navigation)
        // The first time, Tiop shows the « + » of the bar, above it.
        if (tipShown && !state.loading) {
            TiopCoachTip(
                text = stringResource(R.string.today_tip_add),
                action = stringResource(R.string.today_tip_ok),
                onAction = tip::onSeen,
                onDismiss = tip::onSeen,
                bottom = TipAboveBar,
            )
        }
    }
}

/**
 * « Aujourd'hui »: the greeting, the card of the day, « Tu as déjà mangé ? », the leftovers, the week, the quick
 * dishes, the places nearby and the tip of the day. A part without anything to show is left out.
 */
@Composable
internal fun TodayScreen(
    state: TodayUiState,
    actions: TodayActions,
    navigation: TodayLinks,
    modifier: Modifier = Modifier,
) {
    val panels = state.panels
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(
            start = TiopSpacing.space5,
            end = TiopSpacing.space5,
            top = TiopSpacing.space6,
            bottom = TiopSpacing.bottomBarClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space6),
    ) {
        item(key = "greeting") { TodayHeader(state = state, onOpenSettings = navigation.onOpenSettings) }
        state.question?.let { question ->
            item(key = "question") {
                QuestionCard(
                    question = question,
                    today = state.date,
                    onAnswer = { navigation.onAnswer(question) },
                    onNotAMeal = { actions.onNotAMeal(question.expenseId) },
                )
            }
        }
        if (!state.loading) {
            item(key = "card") { DayCard(state = state, actions = actions, navigation = navigation) }
            // What « J'y vais » does, said once, under the card of a dish to buy.
            if (state.cauriConnected && state.eatenToday == null && state.suggestion?.kind == SuggestionKind.Buy) {
                item(key = "buy-note") { TiopNote(text = stringResource(R.string.today_buy_note)) }
            }
            item(key = "meal") {
                MealPrompt(
                    meals = state.mealsToday,
                    energy = panels.energyToday,
                    onLogMeal = navigation.onLogMeal,
                    onOpenDay = { navigation.onOpenDay(state.date) },
                )
            }
        }
        if (state.leftovers.isNotEmpty()) {
            item(key = "leftovers") {
                LeftoversSection(leftovers = state.leftovers, today = state.date, onEat = navigation.onLogMeal)
            }
        }
        item(key = "week") {
            WeekSection(state = state, onOpenWeek = navigation.onOpenWeek, onOpenPlan = navigation.onOpenPlan)
        }
        panelItems(panels = panels, date = state.date, navigation = navigation)
    }
    if (state.choosing) AlternativesSheet(state = state, actions = actions)
}

/** Adds the parts below the week of [panels]: the quick dishes, the places nearby and the tip of the [date]. */
private fun LazyListScope.panelItems(panels: TodayPanels, date: LocalDate, navigation: TodayLinks) {
    if (panels.quick.isNotEmpty()) {
        item(key = "quick") {
            QuickSection(dishes = panels.quick, onOpen = navigation.onCook, onSeeAll = navigation.onOpenRecipes)
        }
    }
    if (panels.nearby.isNotEmpty()) {
        item(key = "nearby") { NearbySection(dishes = panels.nearby, onOpenMap = navigation.onOpenMap) }
    }
    panels.tip?.let { tip ->
        item(key = "tip") { TipSection(tip = tip, onOpen = { navigation.onOpenNutrient(date, tip.nutrient) }) }
    }
}

/** Draws the date and « Bonjour {prénom} », the mascot in the mood of the week, then the gear that opens Réglages. */
@Composable
private fun TodayHeader(state: TodayUiState, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiopGreeting(
            date = state.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()))
                .replaceFirstChar { it.uppercase() },
            firstName = state.firstName,
            modifier = Modifier.weight(1f),
        )
        // The round takes the soft colour of the mood in the Classic style, white glass in the Glass style.
        val round = if (TiopTheme.style == TiopStyle.Glass) TiopTheme.palette.glassSelected else TiopTheme.accent.soft
        Box(
            modifier = Modifier.size(HeaderMascotRound).background(round, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            // At night Tiop sleeps; by day it shows the mood of the week and waves once when the page opens.
            val night = remember { LocalTime.now().let { it >= NIGHT_FROM || it < NIGHT_UNTIL } }
            TiopMascot(
                mood = if (night) Mood.Rest else state.week?.mood ?: Mood.Neutral,
                size = HeaderMascotSize,
                reaction = if (night) MascotReaction.None else MascotReaction.Wave,
            )
        }
        TiopIconButton(
            icon = DesignR.drawable.ic_settings,
            contentDescription = stringResource(R.string.today_settings),
            onClick = onOpenSettings,
        )
    }
}

// The state the preview shows: a dish to cook, a leftover, a place nearby and a tip.
private val PreviewState = TodayUiState(
    loading = false,
    date = LocalDate.parse("2026-12-09"),
    firstName = "Krawist",
    week = null,
    days = listOf(
        DayBalance.Balanced,
        DayBalance.Balanced,
        DayBalance.Partial,
        DayBalance.Empty,
        DayBalance.Empty,
        DayBalance.Empty,
        DayBalance.Empty,
    ),
    mealsThisWeek = 3,
    mealsToday = 0,
    leftovers = listOf(
        LeftoverLine(name = "Ndolé", portions = 1.0, goodUntil = LocalDate.parse("2026-12-10")),
    ),
    eatenToday = null,
    suggestion = SuggestedDish(
        dishId = "1",
        name = "Spaghettis sautés au thon",
        kind = SuggestionKind.Cook,
        reason = SuggestionReason.Protein,
        minutes = 20,
        buy = null,
        photoUrl = null,
    ),
    highlights = emptyList(),
    alternatives = emptyList(),
    choosing = false,
    ask = "",
    question = null,
    cauriConnected = false,
    panels = TodayPanels(
        quick = emptyList(),
        nearby = listOf(
            NearbyDish(
                placeName = "Chez Mama Rose",
                dishName = "Poisson braisé et folong",
                priceFcfa = 2000,
                minutes = 5,
                closesAt = null,
            ),
        ),
        tip = NutritionTip.GreensIron,
        energyToday = null,
    ),
)

@Preview(heightDp = 1600)
@Composable
private fun TodayScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            TodayScreen(
                state = PreviewState,
                actions = PreviewTodayActions,
                navigation = TodayLinks(
                    onOpenSettings = {},
                    onCook = {},
                    onLogMeal = {},
                    onOpenDay = {},
                    onAnswer = {},
                    onOpenPlan = {},
                    onOpenNutrient = { _, _ -> },
                    onOpenRecipes = {},
                    onOpenMap = {},
                    onOpenWeek = {},
                ),
            )
        }
    }
}

/** Actions that do nothing, for the previews. */
private object PreviewTodayActions : TodayActions {
    override fun onChoosing(open: Boolean) = Unit

    override fun onChoose(dish: SuggestedDish) = Unit

    override fun onAskChange(text: String) = Unit

    override fun onAskSubmit() = Unit

    override fun onGo(dish: SuggestedDish) = Unit

    override fun onNotAMeal(expenseId: String) = Unit
}
