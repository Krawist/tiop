package com.tiop.core.design.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val RingSize = 200.dp
private val TrackWidth = 8.dp
private val MascotSize = 60.dp
private const val FULL_TURN = 360f
private const val FROM_NOON = -90f
private const val PAUSED_ALPHA = 0.5f
private const val GLASS_TRACK_ALPHA = 0.55f
private const val SECONDS_PER_MINUTE = 60

// The last seconds turn the arc tomato, to warn that the step is nearly done.
private const val WARNING_SECONDS = 10

/**
 * A cooking timer: a 200 dp ring whose terracotta arc, from noon, is the time left and empties clockwise, tomato in
 * the last 10 seconds and half transparent while [paused]. In the middle, the mascot (on alert at zero), the time left
 * as « 01:24 » and the [totalLabel], such as « sur 2:00 ».
 *
 * @param description What TalkBack reads, such as « Minuteur : 1 min 24 s restantes ».
 */
@Composable
fun TiopTimerRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    paused: Boolean,
    totalLabel: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    val palette = TiopTheme.palette
    val glass = TiopTheme.style == TiopStyle.Glass
    val track = if (glass) palette.surfaceRaised.copy(alpha = GLASS_TRACK_ALPHA) else palette.plantainSoft
    val arcColor = (if (remainingSeconds <= WARNING_SECONDS) palette.tomato else palette.terracottaStrong)
        .let { if (paused) it.copy(alpha = PAUSED_ALPHA) else it }
    val fraction = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f
    val content = @Composable {
        Box(modifier = Modifier.size(RingSize), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize().padding(TrackWidth / 2)) {
                val stroke = TrackWidth.toPx()
                drawArc(
                    color = track,
                    startAngle = 0f,
                    sweepAngle = FULL_TURN,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                    style = Stroke(width = stroke),
                )
                // The time left starts at noon and its end moves back clockwise as it runs out.
                drawArc(
                    color = arcColor,
                    startAngle = FROM_NOON + FULL_TURN * (1 - fraction),
                    sweepAngle = FULL_TURN * fraction,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                TiopMascot(
                    mood = if (remainingSeconds == 0) Mood.Alert else Mood.Neutral,
                    size = MascotSize,
                    contentDescription = null,
                )
                Text(
                    text = clockText(remainingSeconds),
                    style = TiopTheme.type.figureLarge.copy(fontSize = TIME_SIZE.sp, lineHeight = TIME_LINE.sp),
                    color = palette.ink,
                )
                Text(text = totalLabel, style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
            }
        }
    }
    val semantics = modifier.semantics { contentDescription = description }
    if (glass) {
        GlassSurface(shape = CircleShape, modifier = semantics.size(RingSize)) { content() }
    } else {
        Box(modifier = semantics) { content() }
    }
}

// The time left in Outfit 40 sp, as the catalogue sets it.
private const val TIME_SIZE = 40
private const val TIME_LINE = 44

/** Returns [seconds] as a clock reads them, such as « 01:24 ». */
fun clockText(seconds: Int): String = "%02d:%02d".format(seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE)

@Preview
@Composable
private fun TiopTimerRingPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopTimerRing(
                remainingSeconds = 84,
                totalSeconds = 120,
                paused = false,
                totalLabel = "sur 2:00",
                description = "Minuteur",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
