package com.tiop.feature.today.morning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopButtonPair
import com.tiop.core.design.component.TiopFilterChip
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.meal.MorningAnswer
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import com.tiop.feature.today.R
import io.github.krawist.design.glass.GlassScreen
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val MascotSize = 140.dp

/** « Question du matin » with its view model; [onDone] leaves it once the answer is saved. */
@Composable
internal fun MorningRoute(onDone: () -> Unit, viewModel: MorningViewModel = hiltViewModel()) {
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    LaunchedEffect(saved) { if (saved) onDone() }
    MorningScreen(today = viewModel.today, onAnswer = viewModel::onAnswer)
}

/**
 * « Question du matin »: Tiop asks whether there is something to eat [today], « Oui » or « Non », and what it is:
 * leftovers, someone cooks or already bought. Each answer goes to [onAnswer].
 */
@Composable
internal fun MorningScreen(today: LocalDate, onAnswer: (MorningAnswer) -> Unit, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = TiopSpacing.space5, vertical = TiopSpacing.space6),
    ) {
        Text(
            text = today.format(DateTimeFormatter.ofPattern("EEEE d MMMM", locale))
                .replaceFirstChar { it.titlecase(locale) },
            style = TiopTheme.type.subtitle,
            color = TiopTheme.inkMuted,
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TiopMascot(mood = Mood.Suggestion, size = MascotSize)
            Text(
                text = stringResource(R.string.morning_title),
                style = TiopTheme.type.greeting,
                color = TiopTheme.palette.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.morning_text),
                style = TiopTheme.type.body,
                color = TiopTheme.inkMuted,
                textAlign = TextAlign.Center,
            )
        }
        MorningAnswers(onAnswer = onAnswer)
    }
}

/** Draws « Oui » and « Non », then what there is when it is yes: leftovers, someone cooks or already bought. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MorningAnswers(onAnswer: (MorningAnswer) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space4)) {
        TiopButtonPair(
            primary = stringResource(R.string.morning_yes),
            onPrimary = { onAnswer(MorningAnswer.Something) },
            secondary = stringResource(R.string.morning_no),
            onSecondary = { onAnswer(MorningAnswer.Nothing) },
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.morning_what),
                style = TiopTheme.type.subtitle,
                color = TiopTheme.inkMuted,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                listOf(
                    MorningAnswer.Leftovers to R.string.morning_leftovers,
                    MorningAnswer.SomeoneCooks to R.string.morning_someone_cooks,
                    MorningAnswer.Bought to R.string.morning_bought,
                ).forEach { (answer, label) ->
                    TiopFilterChip(label = stringResource(label), selected = false, onClick = { onAnswer(answer) })
                }
            }
        }
    }
}

@Preview(heightDp = 844)
@Composable
private fun MorningScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            MorningScreen(today = LocalDate.parse("2026-12-07"), onAnswer = {})
        }
    }
}
