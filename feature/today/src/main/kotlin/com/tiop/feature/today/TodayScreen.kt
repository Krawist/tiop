package com.tiop.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.SuggestionCardContent
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopIconButton
import com.tiop.core.design.component.TiopNote
import com.tiop.core.design.component.TiopPlaceBox
import com.tiop.core.design.component.TiopSuggestionCard
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.mascot.TiopGreeting
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.place.openDirections
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.suggest.SuggestionKind
import io.github.krawist.design.glass.GlassScreen
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// The mascot of a header, as the catalogue sizes it.
private val HeaderMascotSize = 52.dp

/** « Aujourd'hui » with its view model. */
@Composable
internal fun TodayRoute(navigation: TodayLinks, viewModel: TodayViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TodayScreen(state = state, actions = viewModel, navigation = navigation)
}

/** « Aujourd'hui »: the greeting, the card of the day, then « Ta semaine ». */
@Composable
internal fun TodayScreen(
    state: TodayUiState,
    actions: TodayActions,
    navigation: TodayLinks,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(
            start = TiopSpacing.space5,
            end = TiopSpacing.space5,
            top = TiopSpacing.space6,
            bottom = TiopSpacing.bottomBarClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
    ) {
        item(key = "greeting") {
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
                TiopMascot(mood = state.week?.mood ?: Mood.Neutral, size = HeaderMascotSize)
                TiopIconButton(
                    icon = DesignR.drawable.ic_settings,
                    contentDescription = stringResource(R.string.today_settings),
                    onClick = navigation.onOpenSettings,
                )
            }
        }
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
        if (!state.loading) item(key = "card") { DayCard(state = state, actions = actions, navigation = navigation) }
        // What « J'y vais » does, said once, under the card of a dish to buy.
        if (state.cauriConnected && state.eatenToday == null && state.suggestion?.kind == SuggestionKind.Buy) {
            item(key = "buy-note") { TiopNote(text = stringResource(R.string.today_buy_note)) }
        }
        item(key = "week") { WeekSection(state = state) }
        item(key = "plan") { TiopTextLink(text = stringResource(R.string.today_plan), onClick = navigation.onOpenPlan) }
    }
    if (state.choosing) AlternativesSheet(state = state, actions = actions)
}

/**
 * Draws the card of the day: the meal logged today, or the dish suggested with what to do, or that there is no idea
 * yet.
 */
@Composable
private fun DayCard(state: TodayUiState, actions: TodayActions, navigation: TodayLinks) {
    val suggestion = state.suggestion
    val context = LocalContext.current
    val other = stringResource(R.string.today_other) to { actions.onChoosing(true) }
    when {
        state.eatenToday != null -> TiopSuggestionCard(
            content = SuggestionCardContent(
                label = stringResource(R.string.today_logged_label),
                title = state.eatenToday,
                meta = stringResource(R.string.today_logged_meta),
                sentence = stringResource(R.string.today_logged_text),
            ),
            primary = stringResource(R.string.today_day_summary) to { navigation.onOpenDay(state.date) },
            secondary = stringResource(R.string.today_log_another) to navigation.onLogMeal,
        )
        suggestion != null -> TiopSuggestionCard(
            content = SuggestionCardContent(
                label = stringResource(R.string.today_suggestion_label),
                title = suggestion.name,
                meta = suggestionMeta(suggestion),
                sentence = reasonSentence(reason = suggestion.reason, daysSinceGreen = state.week?.daysSinceGreen),
            ),
            primary = when (suggestion.kind) {
                SuggestionKind.Leftover -> stringResource(R.string.today_eat_leftover) to navigation.onLogMeal
                SuggestionKind.Cook -> stringResource(R.string.today_cook) to { navigation.onCook(suggestion.dishId) }
                SuggestionKind.Buy -> stringResource(R.string.today_go) to {
                    actions.onGo(suggestion)
                    suggestion.buy?.let { context.openDirections(it.place) }
                }
            },
            secondary = other,
            detail = suggestion.buy?.let { buy ->
                { TiopPlaceBox(name = buy.place.name, detail = buyPlaceDetail(buy)) }
            },
        )
        else -> TiopSuggestionCard(
            content = SuggestionCardContent(
                label = stringResource(R.string.today_suggestion_label),
                title = stringResource(R.string.today_none_title),
                meta = "",
                sentence = stringResource(R.string.today_none_text),
            ),
            primary = stringResource(R.string.today_log_another) to navigation.onLogMeal,
            secondary = other,
        )
    }
}

/**
 * Draws « C'était quoi ? » for an expense of Cauri: « Le noter » opens the meal to log, « Pas un repas » forgets
 * it.
 */
@Composable
private fun QuestionCard(question: ExpenseQuestion, today: LocalDate, onAnswer: () -> Unit, onNotAMeal: () -> Unit) {
    TiopCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TiopSpacing.space4),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        ) {
            Text(
                text = stringResource(R.string.today_question_label),
                style = TiopTheme.type.label,
                color = TiopTheme.accent.ink,
            )
            Text(
                text = stringResource(R.string.today_question_title),
                style = TiopTheme.type.rowStrong,
                color = TiopTheme.palette.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(text = questionText(question, today), style = TiopTheme.type.bodySmall, color = TiopTheme.inkMuted)
            TiopButtonPair(
                primary = stringResource(R.string.today_question_answer),
                onPrimary = onAnswer,
                secondary = stringResource(R.string.today_question_not_meal),
                onSecondary = onNotAMeal,
            )
        }
    }
}

@Preview(heightDp = 900)
@Composable
private fun TodayScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            TodayScreen(
                state = TodayUiState(
                    loading = false,
                    date = LocalDate.parse("2026-12-08"),
                    firstName = "Krawist",
                    week = null,
                    days = emptyList(),
                    leftovers = emptyList(),
                    eatenToday = null,
                    suggestion = SuggestedDish(
                        dishId = "1",
                        name = "Spaghettis sautés au thon",
                        kind = SuggestionKind.Cook,
                        reason = com.tiop.core.engine.suggest.SuggestionReason.Protein,
                        minutes = 20,
                        buy = null,
                    ),
                    alternatives = emptyList(),
                    choosing = false,
                    ask = "",
                    question = ExpenseQuestion(
                        expenseId = "1",
                        amountFcfa = 2500,
                        spentAt = Instant.parse("2026-12-08T12:10:00Z"),
                        merchant = "Chez Mama Rose",
                        placeId = null,
                    ),
                    cauriConnected = true,
                ),
                actions = PreviewTodayActions,
                navigation = TodayLinks(onOpenSettings = {
                }, onCook = {}, onLogMeal = {}, onOpenDay = {}, onAnswer = {}, onOpenPlan = {}),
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
