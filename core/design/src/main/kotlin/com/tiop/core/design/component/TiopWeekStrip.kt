package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.week.DayBalance
import io.github.krawist.design.glass.GlassScreen

private val DotSize = 30.dp
private val DotIconSize = 14.dp
private val LetterGap = 6.dp
private val DashWidth = 1.5.dp
private val DashLength = 4.dp

// Today is ringed: a gap of 3 dp in the surface colour, then a ring of 2 dp in the strong green.
private val RingGap = 3.dp
private val RingWidth = 2.dp

// The dashed circle of an empty day is the muted ink, faded so that it stays quiet.
private const val EMPTY_ALPHA = 0.35f

/**
 * The seven days of the week, Monday first: each day's letter of [letters] above a dot of 30 dp coloured by its
 * balance of [days]. A balanced day is green with a check, a partial day amber and an unbalanced day red, each with an
 * arrow down; a day without meals is a dashed circle. The day at [today] is ringed in the strong green.
 *
 * @param description What TalkBack reads for the whole week, such as « Ta semaine : 3 jours équilibrés ».
 */
@Composable
fun TiopWeekStrip(
    letters: List<String>,
    days: List<DayBalance>,
    today: Int?,
    description: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth().semantics { contentDescription = description }) {
        letters.zip(days).forEachIndexed { index, (letter, balance) ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(LetterGap),
            ) {
                Text(
                    text = letter,
                    style = TiopTheme.type.pill.copy(
                        fontWeight = if (index == today) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (index == today) TiopTheme.palette.ink else TiopTheme.inkMuted,
                )
                DayDot(balance = balance, today = index == today)
            }
        }
    }
}

/** Draws the dot of one day of [balance], ringed when it is [today]. */
@Composable
private fun DayDot(balance: DayBalance, today: Boolean) {
    val palette = TiopTheme.palette
    val fill = when (balance) {
        DayBalance.Balanced -> palette.green
        DayBalance.Partial -> palette.amber
        DayBalance.Unbalanced -> palette.red
        DayBalance.Empty -> null
    }
    val dashColor = TiopTheme.inkMuted.copy(alpha = EMPTY_ALPHA)
    val gapColor = palette.surface
    val ringColor = palette.greenStrong
    Box(
        modifier = Modifier
            .size(DotSize)
            .drawBehind {
                // The ring is drawn outside the dot, so that a ringed day takes no more room than the others.
                if (today) {
                    val gap = RingGap.toPx()
                    val ring = RingWidth.toPx()
                    drawCircle(color = gapColor, radius = size.minDimension / 2 + gap, style = Stroke(gap * 2))
                    drawCircle(color = ringColor, radius = size.minDimension / 2 + gap + ring / 2, style = Stroke(ring))
                }
                if (fill == null) {
                    val dash = DashLength.toPx()
                    drawCircle(
                        color = dashColor,
                        radius = (size.minDimension - DashWidth.toPx()) / 2,
                        style = Stroke(
                            width = DashWidth.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                        ),
                    )
                }
            }
            .then(fill?.let { Modifier.background(it, CircleShape) } ?: Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (fill != null) {
            Icon(
                painter = painterResource(
                    if (balance == DayBalance.Balanced) R.drawable.ic_status_good else R.drawable.ic_status_not_enough,
                ),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(DotIconSize),
            )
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
                days = listOf(
                    DayBalance.Balanced,
                    DayBalance.Balanced,
                    DayBalance.Partial,
                    DayBalance.Unbalanced,
                    DayBalance.Empty,
                    DayBalance.Empty,
                    DayBalance.Empty,
                ),
                today = 2,
                description = "Semaine",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
