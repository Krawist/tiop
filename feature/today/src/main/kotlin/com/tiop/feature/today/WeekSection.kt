package com.tiop.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopSectionHeader
import com.tiop.core.design.component.TiopStatTile
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.component.TiopWeekStrip
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.week.DayBalance
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

// Green vegetables are fine until yesterday, due on the second day, late from the third.
private const val GREENS_DUE = 2
private const val GREENS_LATE = 3

/**
 * Draws « Ta semaine »: its days as coloured dots, then the meals with vegetables, the days since the last green
 * vegetables and the meals logged; « Voir le bilan » calls [onOpenWeek], the link under it [onOpenPlan].
 */
@Composable
internal fun WeekSection(state: TodayUiState, onOpenWeek: () -> Unit, onOpenPlan: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopSectionHeader(
            title = stringResource(R.string.today_week),
            action = stringResource(R.string.today_week_all),
            onAction = onOpenWeek,
        )
        TiopCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(TiopSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
            ) {
                if (state.days.isNotEmpty()) {
                    TiopWeekStrip(
                        letters = DayOfWeek.entries.map { it.getDisplayName(TextStyle.NARROW, Locale.getDefault()) },
                        days = state.days,
                        today = state.date.dayOfWeek.ordinal,
                        description = stringResource(
                            R.string.today_week_description,
                            state.days.count { it == DayBalance.Balanced },
                        ),
                    )
                }
                WeekFigures(state = state)
            }
        }
        TiopTextLink(text = stringResource(R.string.today_plan), onClick = onOpenPlan)
    }
}

/** Draws the three figures of the week: meals with vegetables, days since green vegetables, meals logged. */
@Composable
private fun WeekFigures(state: TodayUiState) {
    val palette = TiopTheme.palette
    val week = state.week
    val greens = week?.daysSinceGreen
    Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopStatTile(
            value = stringResource(R.string.today_week_ratio, week?.mealsWithGreen ?: 0, week?.mainMeals ?: 0),
            label = stringResource(R.string.today_week_greens),
            valueColor = palette.greenInk,
            modifier = Modifier.weight(1f),
        )
        TiopStatTile(
            value = greens?.let { stringResource(R.string.today_week_days, it) }
                ?: stringResource(R.string.today_week_never),
            label = stringResource(R.string.today_week_no_greens),
            valueColor = when {
                greens == null || greens >= GREENS_LATE -> palette.redInk
                greens >= GREENS_DUE -> palette.amberInk
                else -> palette.greenInk
            },
            modifier = Modifier.weight(1f),
        )
        TiopStatTile(
            value = state.mealsThisWeek.toString(),
            label = stringResource(R.string.today_week_logged),
            modifier = Modifier.weight(1f),
        )
    }
}
