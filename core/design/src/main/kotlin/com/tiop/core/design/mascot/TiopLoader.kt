// The keyframes copy the timings of the board « Loaders », as fractions of each period.
@file:Suppress("MagicNumber")

package com.tiop.core.design.mascot

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import kotlinx.coroutines.delay

/** Default size of a loader. */
val LoaderSize = 96.dp

// A wait shorter than this shows nothing: a loader that flashes is worse than none.
private const val SHOW_AFTER_MILLIS = 300L

// Periods of the moves of the logo artifact's board « Loaders ».
private const val THINK_MILLIS = 1_600
private const val STEAM_MILLIS = 1_800
private const val SCAN_MILLIS = 1_200
private const val COLOUR_MILLIS = 3_600
private const val LID_MILLIS = 1_000
private const val STIR_MILLIS = 2_400
private const val BREATH_MILLIS = 2_800
private const val WAIT_BLINK_MILLIS = 3_200

private const val THINK_UNITS = 2f
private const val SCAN_UNITS = 3.5f
private const val LID_UNITS = 6f
private const val BREATH_SCALE = 1.04f

/**
 * The mascot while Tiop waits for something, moving according to [kind]. It appears only after 300 ms, so a short wait
 * shows nothing, unless it shows [atOnce] for a pause Tiop takes on purpose; it stays still when the phone asks for no
 * animations. TalkBack reads what it waits for.
 */
@Composable
fun TiopLoader(kind: LoaderKind, modifier: Modifier = Modifier, size: Dp = LoaderSize, atOnce: Boolean = false) {
    var shown by remember { mutableStateOf(atOnce) }
    LaunchedEffect(Unit) {
        delay(SHOW_AFTER_MILLIS)
        shown = true
    }
    if (shown) {
        val description = loaderDescription(kind)
        when (kind) {
            LoaderKind.Thinking -> ThinkingLoader(size, description, modifier)
            LoaderKind.Recognizing -> RecognizingLoader(size, description, modifier)
            LoaderKind.Cooking -> CookingLoader(size, description, modifier)
            LoaderKind.Importing -> ImportingLoader(size, description, modifier)
            LoaderKind.Waiting -> WaitingLoader(size, description, modifier)
        }
    }
}

/** Returns what TalkBack says while Tiop waits for [kind]. */
@Composable
private fun loaderDescription(kind: LoaderKind): String = stringResource(
    when (kind) {
        LoaderKind.Thinking -> R.string.loader_thinking
        LoaderKind.Recognizing -> R.string.loader_recognizing
        LoaderKind.Cooking -> R.string.loader_cooking
        LoaderKind.Importing -> R.string.loader_importing
        LoaderKind.Waiting -> R.string.loader_waiting
    },
)

/** Draws the AI thinking: amber, the eyes up and moving side to side, steam rising. */
@Composable
private fun ThinkingLoader(size: Dp, description: String, modifier: Modifier) {
    val still = TiopTheme.motion.reduced
    val look = swingState(still = still, periodMillis = THINK_MILLIS / 2)
    val steam = riseState(still = still, periodMillis = STEAM_MILLIS)
    val colors = TiopTheme.palette.mascotColors(Mood.Suggestion)
    MascotCanvas(size = size, contentDescription = description, modifier = modifier) {
        val offset = Offset(look.value * THINK_UNITS, 0f)
        MascotPose(
            colors = colors,
            face = MascotFace.Thinking,
            leftLook = offset,
            rightLook = offset,
            steam = steam.value,
        )
    }
}

/** Draws a photo being recognized: the eyes sweep while the pot goes through the colours of the moods. */
@Composable
private fun RecognizingLoader(size: Dp, description: String, modifier: Modifier) {
    val still = TiopTheme.motion.reduced
    val palette = TiopTheme.palette
    val scan = swingState(still = still, periodMillis = SCAN_MILLIS / 2)
    val body = chameleonColor(still)
    val colors = palette.mascotColors(Mood.Neutral)
    MascotCanvas(size = size, contentDescription = description, modifier = modifier) {
        val offset = Offset(scan.value * SCAN_UNITS, 0f)
        MascotPose(
            colors = colors.copy(body = body.value),
            face = MascotFace.Smile,
            leftLook = offset,
            rightLook = offset,
        )
    }
}

/** Returns the body colour of a chameleon: green, then each colour of the moods; green when [still]. */
@Composable
private fun chameleonColor(still: Boolean): State<Color> {
    val palette = TiopTheme.palette
    return if (still) {
        remember { mutableStateOf(palette.green) }
    } else {
        rememberInfiniteTransition(label = "chameleon").animateColor(
            initialValue = palette.green,
            targetValue = palette.green,
            animationSpec = infiniteRepeatable(
                keyframes {
                    durationMillis = COLOUR_MILLIS
                    palette.green at COLOUR_MILLIS / 4
                    palette.amber at COLOUR_MILLIS / 2
                    palette.blue at COLOUR_MILLIS * 3 / 4
                },
            ),
            label = "chameleon",
        )
    }
}

/** Draws something cooking: the lid lifts once a second, as pushed by the steam. */
@Composable
private fun CookingLoader(size: Dp, description: String, modifier: Modifier) {
    val still = TiopTheme.motion.reduced
    val steam = riseState(still = still, periodMillis = STEAM_MILLIS)
    val lift = if (still) {
        remember { mutableStateOf(0f) }
    } else {
        rememberInfiniteTransition(label = "lid").animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                keyframes {
                    durationMillis = LID_MILLIS
                    0f at LID_MILLIS * 6 / 10
                    LID_UNITS at LID_MILLIS * 3 / 4
                    0f at LID_MILLIS
                },
            ),
            label = "lid",
        )
    }
    val colors = TiopTheme.palette.mascotColors(Mood.Neutral)
    MascotCanvas(size = size, contentDescription = description, modifier = modifier) {
        MascotPose(colors = colors, face = MascotFace.Flat, lidLift = lift.value, steam = steam.value)
    }
}

/** Draws a recipe being imported: green, a handle leaves to stir in the pot, then comes back. */
@Composable
private fun ImportingLoader(size: Dp, description: String, modifier: Modifier) {
    val still = TiopTheme.motion.reduced
    val stir = if (still) {
        remember { mutableStateOf(0f) }
    } else {
        rememberInfiniteTransition(label = "stir").animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                keyframes {
                    durationMillis = STIR_MILLIS
                    0f at STIR_MILLIS * 15 / 100
                    1f at STIR_MILLIS / 2 using FastOutSlowInEasing
                    0f at STIR_MILLIS * 85 / 100
                },
            ),
            label = "stir",
        )
    }
    val colors = TiopTheme.palette.mascotColors(Mood.Balanced)
    MascotCanvas(size = size, contentDescription = description, modifier = modifier) {
        MascotPose(colors = colors, face = MascotFace.Smile, stir = stir.value)
    }
}

/** Draws the default wait: the pot breathes and blinks. */
@Composable
private fun WaitingLoader(size: Dp, description: String, modifier: Modifier) {
    val still = TiopTheme.motion.reduced
    val blink = blinkState(still = still, periodMillis = WAIT_BLINK_MILLIS)
    val breath = swingState(still = still, periodMillis = BREATH_MILLIS / 2)
    val colors = TiopTheme.palette.mascotColors(Mood.Neutral)
    MascotCanvas(size = size, contentDescription = description, modifier = modifier) {
        // The swing goes from -1 to 1: the pot grows from its size to 4 % more.
        val grown = 1f + (BREATH_SCALE - 1f) * (breath.value + 1f) / 2f
        MascotPose(colors = colors, face = MascotFace.Smile, eyesOpen = blink.value, breath = grown)
    }
}

/** Returns where the steam is in its rise, from 0 to 1 again and again, or `null` for none when [still]. */
@Composable
private fun riseState(still: Boolean, periodMillis: Int): State<Float?> = if (still) {
    remember { mutableStateOf(null) }
} else {
    rememberInfiniteTransition(label = "steam").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMillis, easing = LinearEasing), RepeatMode.Restart),
        label = "steam",
    )
}

@Preview
@Composable
private fun TiopLoaderPreview() {
    TiopTheme {
        Row(modifier = Modifier.padding(TiopSpacing.space4)) {
            LoaderKind.entries.forEach { TiopLoader(kind = it, size = 72.dp) }
        }
    }
}
