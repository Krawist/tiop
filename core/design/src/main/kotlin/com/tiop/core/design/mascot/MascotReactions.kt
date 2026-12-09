package com.tiop.core.design.mascot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

// How long each reaction lasts; the hand comes up and goes down within a fifth of it.
private const val WAVE_MILLIS = 1_200
private const val CHEER_MILLIS = 1_300
private const val PROUD_MILLIS = 3_000
private const val THINK_MILLIS = 800
private const val RAMP = 5f

// A hop lifts the pot by 10 units; a wave goes up and down twice; the eyes of a thought go 3 units each way.
private const val HOP_UNITS = 10f
private const val WAVES = 2
private const val HOPS = 2
private const val THOUGHTS = 2
private const val THINK_UNITS = 3f
private const val STEAM_RISES = 3

/**
 * Returns how far the [reaction] has played, from 0 to 1, played once each time it changes; 0 when [still] or for no
 * reaction.
 */
@Composable
internal fun reactionProgress(reaction: MascotReaction, still: Boolean): State<Float> {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(reaction, still) {
        progress.snapTo(0f)
        durationOf(reaction).takeIf { !still && it > 0 }?.let {
            progress.animateTo(1f, tween(durationMillis = it, easing = LinearEasing))
        }
    }
    return progress.asState()
}

/** Returns how long the [reaction] plays, in milliseconds; 0 for none. */
private fun durationOf(reaction: MascotReaction): Int = when (reaction) {
    MascotReaction.None -> 0
    MascotReaction.Wave -> WAVE_MILLIS
    MascotReaction.Cheer -> CHEER_MILLIS
    MascotReaction.Proud -> PROUD_MILLIS
    MascotReaction.Think -> THINK_MILLIS
}

/** Returns the [pose] moved by the [reaction] at [progress], from 0 to 1. */
internal fun MascotPose.reacting(reaction: MascotReaction, progress: Float): MascotPose {
    // The hand rises at the start and comes down at the end, so the moves never jump.
    val ramp = min(1f, min(progress * RAMP, (1f - progress) * RAMP)).coerceAtLeast(0f)
    return when (reaction) {
        MascotReaction.None -> this
        MascotReaction.Wave -> copy(wave = ramp * (0.7f + 0.3f * sin(progress * WAVES * 2 * PI.toFloat())))
        MascotReaction.Cheer -> copy(
            face = MascotFace.Happy,
            wave = ramp,
            hop = HOP_UNITS * abs(sin(progress * HOPS * PI.toFloat())),
        )
        MascotReaction.Proud -> copy(face = MascotFace.Happy, steam = (progress * STEAM_RISES) % 1f)
        MascotReaction.Think -> {
            val look = Offset(THINK_UNITS * sin(progress * THOUGHTS * 2 * PI.toFloat()), 0f)
            copy(face = MascotFace.Thinking, leftLook = look, rightLook = look)
        }
    }
}
