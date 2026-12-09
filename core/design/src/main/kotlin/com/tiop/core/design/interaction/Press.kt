package com.tiop.core.design.interaction

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import com.tiop.core.design.theme.TiopTheme

// A pressed element sinks to 96 % and springs back with a little bounce.
private const val PRESSED_SCALE = 0.96f
private const val PRESS_DAMPING = 0.55f

/** Returns the source of the touches of one element, shared by [pressScale] and [tiopClickable]. */
@Composable
fun rememberPress(): MutableInteractionSource = remember { MutableInteractionSource() }

/**
 * Makes the element sink a little while the [source] is pressed, then spring back; nothing when the phone asks for no
 * animations. Put it first in the chain, so that the whole element sinks, its background and its shadow included.
 */
fun Modifier.pressScale(source: InteractionSource): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val reduced = TiopTheme.motion.reduced
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) PRESSED_SCALE else 1f,
        animationSpec = spring(dampingRatio = PRESS_DAMPING, stiffness = Spring.StiffnessMediumLow),
        label = "press",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Makes the element answer a touch: the ripple, a light tick of the phone (unless its touch feedback is off), then
 * [onClick]. Give it the [source] of [pressScale] for the element to sink as well.
 */
fun Modifier.tiopClickable(
    role: Role = Role.Button,
    source: MutableInteractionSource? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val haptics = LocalHapticFeedback.current
    clickable(interactionSource = source, indication = ripple(), enabled = enabled, role = role) {
        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        onClick()
    }
}

/** Plays the happy feedback of a success, such as a meal logged or a recipe finished: a firm confirmation. */
@Composable
fun rememberSuccessFeedback(): () -> Unit {
    val haptics = LocalHapticFeedback.current
    return remember(haptics) { { haptics.performHapticFeedback(HapticFeedbackType.Confirm) } }
}

/**
 * Makes an option answer a touch, as [tiopClickable] does: the ripple, a light tick, then [onClick]; [selected] tells
 * TalkBack whether it is chosen, and an option not [enabled] does not answer.
 */
fun Modifier.tiopSelectable(
    selected: Boolean,
    role: Role = Role.RadioButton,
    source: MutableInteractionSource? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val haptics = LocalHapticFeedback.current
    selectable(selected = selected, interactionSource = source, indication = ripple(), enabled = enabled, role = role) {
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onClick()
    }
}
