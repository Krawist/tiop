package com.tiop.feature.settings.health

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopSingleSelectSheet
import com.tiop.core.design.component.TiopTextLink
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.SportTiming
import com.tiop.feature.settings.R
import com.tiop.feature.settings.sportDaysText
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// The times as the user reads them, such as « 14:00 ».
private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm")

// The time of the main meal until the user sets it.
private val DefaultMealFrom: LocalTime = LocalTime.of(12, 0)
private val DefaultMealTo: LocalTime = LocalTime.of(14, 0)

/**
 * Draws « Ton rythme »: the sport days the sessions read show, when they differ from the usual ones, with « Prendre
 * ces jours », then « Heure du repas » and « Je mange », each opening its sheet; changes go to [actions].
 */
@Composable
internal fun HabitsSection(habits: HabitsUiState, actions: HabitsActions) {
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    TiopSection(title = stringResource(R.string.health_habits)) {
        habits.seenSportDays?.let { seen ->
            Text(
                text = stringResource(R.string.health_seen_sport_days, sportDaysText(seen)),
                style = TiopTheme.type.subtitle,
                color = TiopTheme.inkMuted,
            )
            TiopTextLink(
                text = stringResource(R.string.health_use_seen_sport_days),
                onClick = actions::onUseSeenSportDays,
            )
        }
        TiopCard {
            TiopListRow(
                label = stringResource(R.string.health_meal_time),
                value = mealWindowText(habits),
                onClick = { sheet = MEAL_SHEET },
            )
            TiopListRow(
                label = stringResource(R.string.health_sport_timing),
                value = timingName(habits.sportTiming),
                last = true,
                onClick = { sheet = TIMING_SHEET },
            )
        }
    }
    when (sheet) {
        MEAL_SHEET -> {
            val error = stringResource(R.string.health_meal_time_error)
            TiopEntrySheet(
                title = stringResource(R.string.health_meal_time_sheet),
                initial = mealWindowText(habits),
                onSave = { text -> error.takeUnless { actions.saveMealWindow(text) } },
                onDismiss = { sheet = null },
            )
        }
        TIMING_SHEET -> TiopSingleSelectSheet(
            title = stringResource(R.string.health_sport_timing),
            subtitle = stringResource(R.string.health_sport_timing_subtitle),
            options = SportTiming.entries.map { SelectOption(value = it, title = timingName(it)) },
            selected = habits.sportTiming,
            onSelect = actions::onSportTimingSelected,
            onDismiss = { sheet = null },
        )
        else -> Unit
    }
}

private const val MEAL_SHEET = "meal"
private const val TIMING_SHEET = "timing"

/** Returns the time of the main meal, such as « 14:00 – 17:00 », 12:00 to 14:00 until the user sets it. */
@Composable
private fun mealWindowText(habits: HabitsUiState): String = stringResource(
    R.string.health_meal_time_range,
    (habits.mealFrom ?: DefaultMealFrom).format(TimeFormat),
    (habits.mealTo ?: DefaultMealTo).format(TimeFormat),
)

/** Returns « Avant le sport » or « Après le sport ». */
@Composable
private fun timingName(timing: SportTiming): String = stringResource(
    when (timing) {
        SportTiming.BeforeSport -> R.string.health_before_sport
        SportTiming.AfterSport -> R.string.health_after_sport
    },
)
