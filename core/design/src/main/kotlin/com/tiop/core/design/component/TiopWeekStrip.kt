package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val DayHeight = 36.dp
private val TodayBorder = 2.dp

/**
 * The seven days of the week, Monday first: a 36 dp pill each with its [letters]. A balanced day is leaf, today is
 * circled in terracotta, the others are on the surface of the style.
 *
 * @param description What TalkBack reads for the whole week, such as « Lundi équilibré, mardi aujourd'hui ».
 */
@Composable
fun TiopWeekStrip(
    letters: List<String>,
    states: List<WeekDayState>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val palette = TiopTheme.palette
    Row(
        modifier = modifier.fillMaxWidth().semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
    ) {
        letters.zip(states).forEach { (letter, state) ->
            val dayModifier = Modifier.weight(1f).height(DayHeight)
            val text = @Composable {
                Text(
                    text = letter,
                    style = TiopTheme.type.label,
                    color = when (state) {
                        WeekDayState.Balanced -> palette.onTerracottaStrong
                        WeekDayState.Today -> palette.terracottaStrong
                        WeekDayState.Past, WeekDayState.Coming -> TiopTheme.inkMuted
                    },
                )
            }
            when (state) {
                WeekDayState.Balanced -> Box(
                    modifier = dayModifier.background(palette.leaf, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { text() }
                WeekDayState.Today -> Box(
                    modifier = dayModifier.background(palette.surfaceRaised, CircleShape)
                        .border(TodayBorder, palette.terracottaStrong, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { text() }
                WeekDayState.Past, WeekDayState.Coming -> GlassSurface(
                    shape = CircleShape,
                    modifier = dayModifier,
                    blur = false,
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(DayHeight), contentAlignment = Alignment.Center) {
                        text()
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun TiopWeekStripPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopWeekStrip(
                letters = listOf("L", "M", "M", "J", "V", "S", "D"),
                states = listOf(
                    WeekDayState.Balanced,
                    WeekDayState.Today,
                    WeekDayState.Coming,
                    WeekDayState.Coming,
                    WeekDayState.Coming,
                    WeekDayState.Coming,
                    WeekDayState.Coming,
                ),
                description = "Semaine",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
