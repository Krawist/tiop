package com.tiop.core.design.interaction

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopMotion
import com.tiop.core.design.theme.TiopTheme
import kotlinx.coroutines.delay

// The first elements of a list come one after the other, 40 ms apart, each rising by 16 dp in 300 ms. Those further
// down show at once: they come into view by a scroll, which must not wait.
private const val STAGGERED_COUNT = 8
private const val STAGGER_MILLIS = 40L
private const val APPEAR_MILLIS = 300
private val Rise = 16.dp

/**
 * Makes the element at [index] of a list fade in while it rises a little, a moment after the one before it, the first
 * time it shows; nothing when the phone asks for no animations.
 */
fun Modifier.appear(index: Int): Modifier = composed {
    val still = TiopTheme.motion.reduced || index >= STAGGERED_COUNT
    val shown = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) {
        delay(index * STAGGER_MILLIS)
        shown.animateTo(1f, tween(APPEAR_MILLIS, easing = TiopMotion.Emphasized))
    }
    graphicsLayer {
        alpha = shown.value
        translationY = (1f - shown.value) * Rise.toPx()
    }
}
