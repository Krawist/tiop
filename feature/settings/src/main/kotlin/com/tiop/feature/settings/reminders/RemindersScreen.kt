package com.tiop.feature.settings.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.settings.R
import io.github.krawist.design.glass.GlassScreen
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// The times as the user reads them, such as « 7:45 ».
private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm")

/** « Rappels » with its view model; [onBack] leaves it. */
@Composable
internal fun RemindersRoute(onBack: () -> Unit, viewModel: RemindersViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RemindersScreen(
        uiState = uiState,
        onBack = onBack,
        onSaveMorning = viewModel::saveMorning,
        onSaveMeal = viewModel::saveMeal,
    )
}

/**
 * « Rappels »: the time of the morning question and of the suggestion before the meal, each set in a sheet that
 * saves through [onSaveMorning] or [onSaveMeal].
 */
@Composable
internal fun RemindersScreen(
    uiState: RemindersUiState,
    onBack: () -> Unit,
    onSaveMorning: (String) -> Boolean,
    onSaveMeal: (String) -> Boolean,
    modifier: Modifier = Modifier,
) {
    var editing by rememberSaveable { mutableStateOf<Boolean?>(null) }
    Column(
        modifier = modifier.fillMaxSize().safeDrawingPadding().padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4),
    ) {
        TiopTopBar(
            title = stringResource(R.string.reminders_title),
            backLabel = stringResource(R.string.settings_back),
            onBack = onBack,
        )
        TiopCard {
            TiopListRow(
                label = stringResource(R.string.reminders_morning),
                subtitle = stringResource(R.string.reminders_morning_subtitle),
                value = uiState.morning?.format(TimeFormat),
                onClick = { editing = true },
            )
            TiopListRow(
                label = stringResource(R.string.reminders_meal),
                subtitle = stringResource(R.string.reminders_meal_subtitle),
                value = uiState.meal?.format(TimeFormat) ?: stringResource(R.string.reminders_learned),
                last = true,
                onClick = { editing = false },
            )
        }
        Text(text = stringResource(R.string.reminders_note), style = TiopTheme.type.caption, color = TiopTheme.inkMuted)
    }
    val error = stringResource(R.string.reminders_error)
    when (editing) {
        true -> TiopEntrySheet(
            title = stringResource(R.string.reminders_morning),
            initial = uiState.morning?.format(TimeFormat).orEmpty(),
            onSave = { text -> error.takeUnless { onSaveMorning(text) } },
            onDismiss = { editing = null },
        )
        false -> TiopEntrySheet(
            title = stringResource(R.string.reminders_meal_sheet),
            initial = uiState.meal?.format(TimeFormat).orEmpty(),
            onSave = { text -> error.takeUnless { onSaveMeal(text) } },
            onDismiss = { editing = null },
        )
        null -> Unit
    }
}

@Preview
@Composable
private fun RemindersScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            RemindersScreen(
                uiState = RemindersUiState(morning = LocalTime.parse("07:45"), meal = null),
                onBack = {},
                onSaveMorning = { true },
                onSaveMeal = { true },
            )
        }
    }
}
