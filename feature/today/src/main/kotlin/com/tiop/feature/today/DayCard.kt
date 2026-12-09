package com.tiop.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.tiop.core.design.component.SuggestionCardContent
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopPlaceBox
import com.tiop.core.design.component.TiopSuggestionCard
import com.tiop.core.design.nutrition.TiopStatusPill
import com.tiop.core.design.nutrition.nutrientName
import com.tiop.core.design.place.openDirections
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.nutrition.NutrientHighlight
import com.tiop.core.engine.suggest.SuggestionKind
import java.time.LocalDate
import java.util.Locale

/**
 * Draws the card of the day: the meal logged today, or the dish suggested with what to do, or that there is no idea
 * yet.
 */
@Composable
internal fun DayCard(state: TodayUiState, actions: TodayActions, navigation: TodayLinks) {
    val suggestion = state.suggestion
    val context = LocalContext.current
    val other = stringResource(R.string.today_other) to { actions.onChoosing(true) }
    when {
        state.eatenToday != null -> TiopSuggestionCard(
            content = SuggestionCardContent(
                label = stringResource(R.string.today_logged_label),
                title = state.eatenToday,
                meta = null,
                sentence = stringResource(R.string.today_logged_text),
                photoUrl = null,
            ),
            primary = stringResource(R.string.today_log_another) to navigation.onLogMeal,
            secondary = null,
        )
        suggestion != null -> TiopSuggestionCard(
            content = SuggestionCardContent(
                label = stringResource(R.string.today_suggestion_label),
                title = suggestion.name,
                meta = suggestionChip(suggestion),
                sentence = reasonSentence(reason = suggestion.reason, daysSinceGreen = state.week?.daysSinceGreen),
                photoUrl = suggestion.photoUrl,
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
            highlights = state.highlights.takeIf { it.isNotEmpty() }?.let { { HighlightPills(highlights = it) } },
            detail = suggestion.buy?.let { buy ->
                { TiopPlaceBox(name = buy.place.name, detail = buyPlaceDetail(buy)) }
            },
        )
        else -> TiopSuggestionCard(
            content = SuggestionCardContent(
                label = stringResource(R.string.today_suggestion_label),
                title = stringResource(R.string.today_none_title),
                meta = null,
                sentence = stringResource(R.string.today_none_text),
                photoUrl = null,
            ),
            primary = stringResource(R.string.today_log_another) to navigation.onLogMeal,
            secondary = other,
        )
    }
}

/** Draws each nutrient of [highlights] as its status pill followed by its name, such as « Bon protéines ». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HighlightPills(highlights: List<NutrientHighlight>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1),
    ) {
        highlights.forEach { highlight ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TiopStatusPill(status = highlight.status)
                Text(
                    text = nutrientName(highlight.nutrient).lowercase(Locale.getDefault()),
                    style = TiopTheme.type.caption,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}

/**
 * Draws « C'était quoi ? » for an expense of Cauri: « Le noter » opens the meal to log, « Pas un repas » forgets
 * it.
 */
@Composable
internal fun QuestionCard(question: ExpenseQuestion, today: LocalDate, onAnswer: () -> Unit, onNotAMeal: () -> Unit) {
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
