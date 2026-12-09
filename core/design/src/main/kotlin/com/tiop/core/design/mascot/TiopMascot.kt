package com.tiop.core.design.mascot

import androidx.compose.animation.core.Animatable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import kotlinx.coroutines.delay

/** Default size of the mascot, as on « Bienvenue ». */
val MascotSize = 120.dp

// The eyes blink once every four seconds and stay closed for a tenth of a second.
private const val BLINK_PERIOD_MILLIS = 4_000
private const val BLINK_MILLIS = 120
private const val CLOSED_EYE = 0.1f

// Each pupil glances aside on its own, after its own pause, by up to two units: the eyes of a chameleon. Between two
// glances nothing moves, so the screen is not redrawn: a motion that never stops redraws it 120 times a second.
private const val LEFT_PAUSE_MILLIS = 2_600L
private const val RIGHT_PAUSE_MILLIS = 3_400L
private const val GLANCE_MILLIS = 450
private const val DRIFT_UNITS = 2f

/**
 * Tiop's mascot: a cooking pot with the eyes of a chameleon, whose colour and face follow the [mood]. The eyes blink
 * and move each on its own, unless the phone asks for no animations. A [reaction] plays once each time it changes,
 * such as a cheer when a meal is logged; its face stays while it is set.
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
    reaction: MascotReaction = MascotReaction.None,
) {
    val still = TiopTheme.motion.reduced
    val played = reactionProgress(reaction = reaction, still = still)
    val blink = blinksState(still = still)
    val leftDrift = glancesState(still = still, pauseMillis = LEFT_PAUSE_MILLIS)
    val rightDrift = glancesState(still = still, pauseMillis = RIGHT_PAUSE_MILLIS)
    val colors = TiopTheme.palette.mascotColors(mood)
    MascotCanvas(size = size, contentDescription = contentDescription, modifier = modifier) {
        MascotPose(
            colors = colors,
            face = mood.face(),
            eyebrow = mood == Mood.Alert,
            leftLook = Offset(leftDrift.value * DRIFT_UNITS, 0f),
            rightLook = Offset(rightDrift.value * DRIFT_UNITS, 0f),
            eyesOpen = blink.value,
        ).reacting(reaction = reaction, progress = played.value)
    }
}

/** Returns how open the eyes are: 1, then a quick blink every four seconds, and nothing moving in between. */
@Composable
private fun blinksState(still: Boolean): State<Float> {
    val open = remember { Animatable(1f) }
    LaunchedEffect(still) {
        open.snapTo(1f)
        while (!still) {
            delay((BLINK_PERIOD_MILLIS - BLINK_MILLIS).toLong())
            open.animateTo(CLOSED_EYE, tween(BLINK_MILLIS / 2))
            open.animateTo(1f, tween(BLINK_MILLIS / 2))
        }
    }
    return open.asState()
}

/** Returns where a pupil looks, from -1 to 1: it glances aside after each pause, or stays at 0 when [still]. */
@Composable
private fun glancesState(still: Boolean, pauseMillis: Long): State<Float> {
    val look = remember { Animatable(0f) }
    LaunchedEffect(still) {
        look.snapTo(0f)
        var side = 1f
        while (!still) {
            delay(pauseMillis)
            look.animateTo(side, tween(GLANCE_MILLIS))
            side = -side
        }
    }
    return look.asState()
}

/** Draws the mascot in the [pose] read at each frame, with [contentDescription] for TalkBack when there is one. */
@Composable
internal fun MascotCanvas(
    size: Dp,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    pose: () -> MascotPose,
) {
    val semantics = contentDescription?.let { Modifier.semantics { this.contentDescription = it } } ?: Modifier
    Canvas(modifier = modifier.size(size).then(semantics)) { drawMascot(pose()) }
}

/** Returns the expression of the mascot in [this] mood. */
private fun Mood.face(): MascotFace = when (this) {
    Mood.Neutral -> MascotFace.Smile
    Mood.Balanced -> MascotFace.BigSmile
    Mood.Suggestion -> MascotFace.Thinking
    Mood.Alert -> MascotFace.Flat
    Mood.Rest -> MascotFace.Asleep
}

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

/** Returns how open the eyes are, from 1 to nearly closed, with a blink at the end of each [periodMillis]. */
@Composable
internal fun blinkState(still: Boolean, periodMillis: Int): State<Float> = if (still) {
    remember { mutableFloatStateOf(1f) }
} else {
    rememberInfiniteTransition(label = "blink").animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = periodMillis
                1f at periodMillis - BLINK_MILLIS
                CLOSED_EYE at periodMillis - BLINK_MILLIS / 2
                1f at periodMillis
            },
        ),
        label = "blink",
    )
}

/** Returns a value going from -1 to 1 and back in twice [periodMillis], or 0 when [still]. */
@Composable
internal fun swingState(still: Boolean, periodMillis: Int): State<Float> = if (still) {
    remember { mutableFloatStateOf(0f) }
} else {
    rememberInfiniteTransition(label = "swing").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing), RepeatMode.Reverse),
        label = "swing",
    )
}

/** Returns the colours of the mascot in [mood]: the identity green without a mood, else the mood's colour. */
internal fun TiopPalette.mascotColors(mood: Mood): MascotColors {
    val (body, lid, mouth) = when (mood) {
        Mood.Neutral -> Triple(green, greenStrong, ink)
        Mood.Balanced -> Triple(green, greenInk, ink)
        Mood.Suggestion -> Triple(amber, amberInk, ink)
        Mood.Alert -> Triple(red, redInk, surface)
        Mood.Rest -> Triple(blue, blueInk, surface)
    }
    return MascotColors(body = body, lid = lid, mouth = mouth, eyeWhite = surface, pupil = ink, steam = line)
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
