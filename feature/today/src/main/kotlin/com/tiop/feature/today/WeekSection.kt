package com.tiop.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopWeekStrip
import com.tiop.core.design.component.WeekDayState
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

// Green vegetables are fine until yesterday, due on the second day, late from the third.
private const val GREENS_DUE = 2
private const val GREENS_LATE = 3

/** Draws « Ta semaine »: its days, then the green vegetables, the protein and the leftovers. */
@Composable
internal fun WeekSection(state: TodayUiState) {
    val palette = TiopTheme.palette
    val week = state.week
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
        Text(
            text = stringResource(R.string.today_week),
            style = TiopTheme.type.headline,
            color = palette.ink,
            modifier = Modifier.semantics { heading() },
        )
        if (state.days.isNotEmpty()) {
            TiopWeekStrip(
                letters = DayOfWeek.entries.map { it.getDisplayName(TextStyle.NARROW, Locale.getDefault()) },
                states = state.days,
                description = stringResource(
                    R.string.today_week_description,
                    state.days.count { it == WeekDayState.Balanced },
                ),
            )
        }
        TiopCard {
            GreensRow(days = week?.daysSinceGreen)
            val missing = week?.mealsWithoutProtein ?: 0
            TiopListRow(
                label = stringResource(R.string.today_protein),
                value = if (missing == 0) {
                    stringResource(R.string.today_protein_ok)
                } else {
                    pluralStringResource(R.plurals.today_protein_missing, missing, missing)
                },
                valueColor = if (missing == 0) palette.leafInk else palette.tomatoInk,
            )
            TiopListRow(
                label = stringResource(R.string.today_leftovers),
                value = state.leftovers.firstOrNull()?.let {
                    stringResource(R.string.today_leftover_line, it.name, portionsText(it.portions))
                } ?: stringResource(R.string.today_leftovers_none),
                last = true,
            )
        }
    }
}

/** Draws when the last green vegetables were eaten, [days] ago, in leaf, plantain when due, tomato when late. */
@Composable
private fun GreensRow(days: Int?) {
    val palette = TiopTheme.palette
    TiopListRow(
        label = stringResource(R.string.today_greens),
        value = when (days) {
            null -> stringResource(R.string.today_greens_none)
            0 -> stringResource(R.string.today_greens_today)
            1 -> stringResource(R.string.today_greens_yesterday)
            else -> stringResource(R.string.today_greens_days, days)
        },
        valueColor = when {
            days == null || days >= GREENS_LATE -> palette.tomatoInk
            days >= GREENS_DUE -> palette.plantainInk
            else -> palette.leafInk
        },
    )
}
