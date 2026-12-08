package com.tiop.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopIconButton
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSegmentedControl
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.LocalAccent
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.meal.PortionSize
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * « Historique » with its view model; [onAddMeal] opens « Enregistrer un repas », [onOpenNutrition] the nutrition of a
 * meal eaten.
 */
@Composable
internal fun HistoryRoute(
    onAddMeal: () -> Unit,
    onOpenNutrition: (dishId: String, portions: Double) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(state = state, actions = viewModel, onAddMeal = onAddMeal, onOpenNutrition = onOpenNutrition)
}

/** « Historique »: the week or the month, how many meals it holds, then its meals day by day. */
@Composable
internal fun HistoryScreen(
    state: HistoryUiState,
    actions: HistoryActions,
    onAddMeal: () -> Unit,
    onOpenNutrition: (dishId: String, portions: Double) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.history_title),
                    style = TiopTheme.type.title,
                    color = TiopTheme.palette.ink,
                    modifier = Modifier.semantics { heading() },
                )
                TiopIconButton(
                    icon = DesignR.drawable.ic_plus,
                    contentDescription = stringResource(R.string.history_add),
                    onClick = onAddMeal,
                )
            }
        }
        item(key = "period") {
            TiopSegmentedControl(
                options = listOf(stringResource(R.string.history_week), stringResource(R.string.history_month)),
                selected = state.period.ordinal,
                onSelect = { actions.onPeriodSelected(HistoryPeriod.entries[it]) },
            )
        }
        item(key = "summary") { PeriodSummary(state = state) }
        if (!state.loading && state.days.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.history_empty),
                    style = TiopTheme.type.body,
                    color = TiopTheme.inkMuted,
                )
            }
        }
        if (state.days.isNotEmpty()) {
            item(key = "meals") { MealList(days = state.days, onEdit = actions::onEdit) }
        }
    }
    state.editing?.let { MealSheet(row = it, actions = actions, onOpenNutrition = onOpenNutrition) }
}

/**
 * Draws the period with the mascot in the mood of the week: « Semaine du 30 novembre », how many meals had vegetables
 * (or how many meals the month holds), and what Tiop says of the week.
 */
@Composable
private fun PeriodSummary(state: HistoryUiState) {
    val locale = Locale.getDefault()
    val title = when (state.period) {
        HistoryPeriod.Week -> stringResource(
            R.string.history_week_of,
            state.start.format(DateTimeFormatter.ofPattern("d MMMM", locale)),
        )
        HistoryPeriod.Month -> stringResource(
            R.string.history_month_of,
            state.start.format(DateTimeFormatter.ofPattern("MMMM", locale)),
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocalAccent.current.soft, RoundedCornerShape(TiopRadius.large))
            .padding(TiopSpacing.space4),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val week = state.week
        TiopMascot(mood = week?.mood ?: Mood.Neutral, size = TiopSpacing.space8 * 2, contentDescription = null)
        Column {
            Text(text = title, style = TiopTheme.type.label, color = LocalAccent.current.ink)
            Text(
                text = if (state.period == HistoryPeriod.Week && week != null && week.mainMeals > 0) {
                    stringResource(R.string.history_greens, week.mealsWithGreen, week.mainMeals)
                } else {
                    pluralStringResource(R.plurals.history_meal_count, state.mealCount, state.mealCount)
                },
                style = TiopTheme.type.body.copy(fontWeight = TiopTheme.type.label.fontWeight),
                color = TiopTheme.palette.ink,
            )
            week?.let {
                Text(
                    text = remarkText(remark = it.remark, repeatedDish = state.repeatedDish),
                    style = TiopTheme.type.subtitle,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}

/** Draws the meals of the [days] in one card, the day before the first meal of each. */
@Composable
private fun MealList(days: List<MealDay>, onEdit: (MealRow) -> Unit) {
    val rows = days.flatMap { day -> day.meals.mapIndexed { index, row -> Triple(day.date, index == 0, row) } }
    TiopCard {
        rows.forEachIndexed { index, (date, first, row) ->
            TiopListRow(
                label = row.dishName ?: stringResource(R.string.history_removed_dish),
                leading = if (first) dayLabel(date) else "",
                subtitle = mealMeta(row),
                last = index == rows.lastIndex,
                onClick = { onEdit(row) },
            )
        }
    }
}

/** Returns the short day of [date], such as « Dim. 6 ». */
@Composable
private fun dayLabel(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("EEE d", Locale.getDefault())).replaceFirstChar { it.uppercase() }

@Preview(heightDp = 900)
@Composable
private fun HistoryScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            Box {
                HistoryScreen(
                    state = HistoryUiState(
                        loading = false,
                        period = HistoryPeriod.Week,
                        start = LocalDate.parse("2026-11-30"),
                        mealCount = 0,
                        days = emptyList(),
                        week = null,
                        repeatedDish = null,
                        editing = null,
                    ),
                    actions = PreviewHistoryActions,
                    onAddMeal = {},
                    onOpenNutrition = { _, _ -> },
                )
            }
        }
    }
}

/** Actions that do nothing, for the previews. */
private object PreviewHistoryActions : HistoryActions {
    override fun onPeriodSelected(period: HistoryPeriod) = Unit

    override fun onEdit(row: MealRow?) = Unit

    override fun onResize(size: PortionSize) = Unit

    override fun onDelete() = Unit
}
