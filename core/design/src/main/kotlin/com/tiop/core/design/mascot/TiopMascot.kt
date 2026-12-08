// The drawing copies the coordinates of the logo artifact, on a square of 120 units: naming each would hide the shape.
@file:Suppress("MagicNumber")

package com.tiop.core.design.mascot

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.theme.TiopPalette
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood

// The drawing is made on a square of 120 units, as in the logo artifact, then scaled to the size asked.
private const val UNITS = 120f
private const val LEFT_EYE_X = 42f
private const val RIGHT_EYE_X = 78f
private const val EYE_Y = 40f
private const val EYE_RADIUS = 15f
private const val WHITE_RADIUS = 9f
private const val PUPIL_RADIUS = 4.5f
private const val LINE_WIDTH = 3.5f
private const val HANDLE_WIDTH = 7f

// The eyes blink once every four seconds and stay closed for a tenth of a second.
private const val BLINK_PERIOD_MILLIS = 4_000
private const val BLINK_MILLIS = 120
private const val CLOSED_EYE = 0.1f

// Each pupil drifts on its own, with its own period, by up to two units: the eyes of a chameleon.
private const val LEFT_DRIFT_MILLIS = 2_600
private const val RIGHT_DRIFT_MILLIS = 3_400
private const val DRIFT_UNITS = 2f

/**
 * Tiop's mascot: a cooking pot with the eyes of a chameleon, whose colour and face follow the [mood]. The eyes blink
 * and move each on its own, unless the phone asks for no animations.
 *
 * @param contentDescription What TalkBack says of it; `null` when it is only decoration, as next to a text that says
 *   the same.
 */
@Composable
fun TiopMascot(
    mood: Mood,
    modifier: Modifier = Modifier,
    size: Dp = MascotSize,
    contentDescription: String? = moodDescription(mood),
) {
    val colors = TiopTheme.palette.mascotColors(mood)
    val still = TiopTheme.motion.reduced
    val blink = blinkState(still)
    val leftDrift = driftState(still = still, periodMillis = LEFT_DRIFT_MILLIS)
    val rightDrift = driftState(still = still, periodMillis = RIGHT_DRIFT_MILLIS)
    val semantics = contentDescription?.let { description ->
        Modifier.semantics { this.contentDescription = description }
    }
    Canvas(modifier = modifier.size(size).then(semantics ?: Modifier)) {
        scale(scale = this.size.minDimension / UNITS, pivot = Offset.Zero) {
            drawPot(colors)
            drawFace(
                mood = mood,
                colors = colors,
                blink = blink.value,
                leftDrift = leftDrift.value,
                rightDrift = rightDrift.value,
            )
        }
    }
}

/** Default size of the mascot, as on « Bienvenue ». */
val MascotSize = 120.dp

/** Returns what TalkBack says of the mascot in [mood], such as « Tiop sourit : ta semaine va bien ». */
@Composable
private fun moodDescription(mood: Mood): String = stringResource(
    when (mood) {
        Mood.Neutral -> R.string.mascot_neutral
        Mood.Balanced -> R.string.mascot_balanced
        Mood.Suggestion -> R.string.mascot_suggestion
        Mood.Alert -> R.string.mascot_alert
        Mood.Rest -> R.string.mascot_rest
    },
)

/** Returns how open the eyes are, from 1 to [CLOSED_EYE], blinking once every [BLINK_PERIOD_MILLIS]. */
@Composable
private fun blinkState(still: Boolean): State<Float> = if (still) {
    remember { mutableFloatStateOf(1f) }
} else {
    rememberInfiniteTransition(label = "blink").animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = BLINK_PERIOD_MILLIS
                1f at BLINK_PERIOD_MILLIS - BLINK_MILLIS
                CLOSED_EYE at BLINK_PERIOD_MILLIS - BLINK_MILLIS / 2
                1f at BLINK_PERIOD_MILLIS
            },
        ),
        label = "blink",
    )
}

/** Returns a value going from -1 to 1 and back in [periodMillis], which moves a pupil. */
@Composable
private fun driftState(still: Boolean, periodMillis: Int): State<Float> = if (still) {
    remember { mutableFloatStateOf(0f) }
} else {
    rememberInfiniteTransition(label = "drift").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
}

/** Returns the colours of the mascot in [mood]: the identity terracotta without a mood, else the mood's colour. */
internal fun TiopPalette.mascotColors(mood: Mood): MascotColors {
    val (body, lid, mouth) = when (mood) {
        Mood.Neutral -> Triple(terracotta, terracottaStrong, ink)
        Mood.Balanced -> Triple(leaf, leafInk, ink)
        Mood.Suggestion -> Triple(plantain, plantainInk, ink)
        Mood.Alert -> Triple(tomato, tomatoInk, surface)
        Mood.Rest -> Triple(indigo, indigoInk, surface)
    }
    return MascotColors(body = body, lid = lid, mouth = mouth, eyeWhite = surface, pupil = ink)
}

/** Draws the pot: its two curled handles, its body and its rim. */
private fun DrawScope.drawPot(colors: MascotColors) {
    val handle = Stroke(width = HANDLE_WIDTH, cap = StrokeCap.Round)
    drawPath(
        path = Path().apply {
            moveTo(18f, 62f)
            cubicTo(4f, 62f, 4f, 82f, 18f, 82f)
        },
        color = colors.body,
        style = handle,
    )
    drawPath(
        path = Path().apply {
            moveTo(102f, 62f)
            cubicTo(116f, 62f, 116f, 82f, 102f, 82f)
        },
        color = colors.body,
        style = handle,
    )
    drawPath(
        path = Path().apply {
            moveTo(18f, 56f)
            lineTo(102f, 56f)
            lineTo(102f, 74f)
            quadraticTo(102f, 106f, 60f, 106f)
            quadraticTo(18f, 106f, 18f, 74f)
            close()
        },
        color = colors.body,
    )
    drawRoundRect(
        color = colors.lid,
        topLeft = Offset(12f, 50f),
        size = Size(96f, 10f),
        cornerRadius = CornerRadius(5f),
    )
}

/**
 * Draws the eyes and the mouth of [mood]. The eyes are open by [blink] (1 open, near 0 closed), and each pupil is
 * moved by its drift, from -1 to 1.
 */
private fun DrawScope.drawFace(mood: Mood, colors: MascotColors, blink: Float, leftDrift: Float, rightDrift: Float) {
    drawCircle(color = colors.body, radius = EYE_RADIUS, center = Offset(LEFT_EYE_X, EYE_Y))
    drawCircle(color = colors.body, radius = EYE_RADIUS, center = Offset(RIGHT_EYE_X, EYE_Y))
    val line = Stroke(width = LINE_WIDTH, cap = StrokeCap.Round)
    if (mood == Mood.Rest) {
        // Asleep: the eyes are two closed arcs.
        drawPath(path = arc(Offset(34f, 41f), Offset(42f, 47f), Offset(50f, 41f)), color = colors.mouth, style = line)
        drawPath(path = arc(Offset(70f, 41f), Offset(78f, 47f), Offset(86f, 41f)), color = colors.mouth, style = line)
    } else {
        // Looking for an idea, the pupils look up and to the right.
        val look = if (mood == Mood.Suggestion) Offset(3f, -4f) else Offset(0f, if (mood == Mood.Alert) 2f else 1f)
        drawEye(x = LEFT_EYE_X, look = look + Offset(leftDrift * DRIFT_UNITS, 0f), open = blink, colors = colors)
        drawEye(x = RIGHT_EYE_X, look = look + Offset(rightDrift * DRIFT_UNITS, 0f), open = blink, colors = colors)
    }
    val mouth = when (mood) {
        Mood.Neutral -> arc(Offset(50f, 84f), Offset(60f, 92f), Offset(70f, 84f))
        Mood.Balanced -> arc(Offset(46f, 82f), Offset(60f, 96f), Offset(74f, 82f))
        Mood.Suggestion -> arc(Offset(54f, 86f), Offset(62f, 84f), Offset(68f, 88f))
        Mood.Alert -> arc(Offset(50f, 87f), Offset(60f, 87f), Offset(70f, 87f))
        Mood.Rest -> arc(Offset(54f, 85f), Offset(60f, 89f), Offset(66f, 85f))
    }
    drawPath(path = mouth, color = colors.mouth, style = line)
    if (mood == Mood.Alert) {
        // One eyebrow raised, above the right eye.
        drawPath(path = arc(Offset(68f, 18f), Offset(78f, 10f), Offset(90f, 16f)), color = colors.pupil, style = line)
    }
}

/** Draws one open eye at [x]: its white, and its pupil moved by [look]; [open] squashes it when it blinks. */
private fun DrawScope.drawEye(x: Float, look: Offset, open: Float, colors: MascotColors) {
    scale(scaleX = 1f, scaleY = open, pivot = Offset(x, EYE_Y)) {
        drawCircle(color = colors.eyeWhite, radius = WHITE_RADIUS, center = Offset(x, EYE_Y))
        drawCircle(color = colors.pupil, radius = PUPIL_RADIUS, center = Offset(x, EYE_Y) + look)
    }
}

/** Returns a curve from [start] to [end], bent towards [control]. */
private fun arc(start: Offset, control: Offset, end: Offset) = Path().apply {
    moveTo(start.x, start.y)
    quadraticTo(control.x, control.y, end.x, end.y)
}

@Preview
@Composable
private fun TiopMascotPreview() {
    TiopTheme {
        Row(modifier = Modifier.padding(TiopSpacing.space4)) {
            Mood.entries.forEach { TiopMascot(mood = it, size = 72.dp) }
        }
    }
}
