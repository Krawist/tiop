package com.tiop.core.design.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.IntOffset

/**
 * The motion language of Tiop, the same as Cauri's and Griot's: the durations and easings every animation uses, and
 * the transitions built from them. With Android's « Supprimer les animations » ([reduced]), everything happens at
 * once.
 *
 * @property reduced Whether the phone asks for no animations: every spec snaps and every transition is none.
 */
// One function per kind of motion of the app.
@Suppress("TooManyFunctions")
@Immutable
class TiopMotion(val reduced: Boolean) {
    /** A [duration] in milliseconds along [easing]; a snap when motion is reduced. */
    fun <T> tween(duration: Int = MEDIUM, easing: Easing = Standard): FiniteAnimationSpec<T> =
        if (reduced) snap() else tween(durationMillis = duration, easing = easing)

    /** A screen opened from another: it slides in a little from the side and grows into place while it fades in. */
    fun screenEnter(): EnterTransition = enter {
        slideInHorizontally(tween<IntOffset>(LONG, Emphasized)) { it / SLIDE_FRACTION } +
            scaleIn(tween(LONG, Emphasized), initialScale = OPENING_SCALE) +
            fadeIn(tween(MEDIUM))
    }

    /** The screen left for another: it fades out, quickly. */
    fun screenExit(): ExitTransition = exit { fadeOut(tween(SHORT, Exit)) }

    /** The screen coming back after a back: it slides in a little from the other side. */
    fun screenPopEnter(): EnterTransition = enter {
        slideInHorizontally(tween<IntOffset>(LONG, Emphasized)) { -it / SLIDE_FRACTION } + fadeIn(tween(MEDIUM))
    }

    /** The screen closed by a back: it slides away to the side while it fades out. */
    fun screenPopExit(): ExitTransition = exit {
        slideOutHorizontally(tween<IntOffset>(MEDIUM, Exit)) { it / SLIDE_FRACTION } + fadeOut(tween(SHORT, Exit))
    }

    /** A tab: it fades in while it rises a little, side by side with the others. */
    fun tabEnter(): EnterTransition = enter {
        fadeIn(tween(MEDIUM)) + slideInVertically(tween<IntOffset>(LONG, Emphasized)) { it / TAB_RISE_FRACTION }
    }

    /** The tab left for another. */
    fun tabExit(): ExitTransition = exit { fadeOut(tween(SHORT, Exit)) }

    /** A bar that rises from the bottom, such as the bottom bar. */
    fun barEnter(): EnterTransition = enter {
        slideInVertically(tween<IntOffset>(MEDIUM, Emphasized)) { it } + fadeIn(tween(SHORT))
    }

    /** A bar that goes back down. */
    fun barExit(): ExitTransition = exit {
        slideOutVertically(tween<IntOffset>(SHORT, Exit)) { it } + fadeOut(tween(SHORT, Exit))
    }

    /** The next step of a flow, such as « Bienvenue »: it comes from the side it goes [forward] to, as it fades in. */
    fun stepEnter(forward: Boolean): EnterTransition = enter {
        slideInHorizontally(tween<IntOffset>(LONG, Emphasized)) {
            if (forward) it / STEP_FRACTION else -it / STEP_FRACTION
        } +
            fadeIn(tween(MEDIUM))
    }

    /** The step left: it goes away to the other side while it fades out. */
    fun stepExit(forward: Boolean): ExitTransition = exit {
        slideOutHorizontally(tween<IntOffset>(MEDIUM, Exit)) {
            if (forward) -it / STEP_FRACTION else it / STEP_FRACTION
        } +
            fadeOut(tween(SHORT, Exit))
    }

    /** A floating button that comes back: it rises from below the screen while it fades in. */
    fun fabEnter(): EnterTransition = enter {
        slideInVertically(tween(MEDIUM, Emphasized)) { it * 2 } + fadeIn(tween(SHORT))
    }

    /** A floating button that leaves: it goes down below the screen while it fades out. */
    fun fabExit(): ExitTransition = exit {
        slideOutVertically(tween(MEDIUM, Exit)) { it * 2 } + fadeOut(tween(SHORT, Exit))
    }

    /** Returns the [transition], or none when motion is reduced. */
    private inline fun enter(transition: () -> EnterTransition) = if (reduced) EnterTransition.None else transition()

    /** Returns the [transition], or none when motion is reduced. */
    private inline fun exit(transition: () -> ExitTransition) = if (reduced) ExitTransition.None else transition()

    companion object {
        /** A touch answered, a fade out: 150 ms. */
        const val SHORT = 150

        /** Most changes of state: 250 ms. */
        const val MEDIUM = 250

        /** A screen coming in: 400 ms. */
        const val LONG = 400

        /** Changes of state within a screen: quick to start, gentle to end. */
        val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

        /** What comes in: it arrives fast and settles slowly. */
        val Emphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

        /** Something that grows in place, such as the label of a tab: it goes a little past its size, then settles. */
        val Overshoot: Easing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.12f)

        /** What leaves: it starts slowly and goes away fast. */
        val Exit: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

        // A screen opens from 96 % of its size; a tab rises by a fortieth of its height.
        private const val OPENING_SCALE = 0.96f
        private const val TAB_RISE_FRACTION = 40

        // A step of a flow slides by a fifth of the width.
        private const val STEP_FRACTION = 5

        // Screens slide by a tenth of their width: enough to feel the direction, never a full swipe.
        private const val SLIDE_FRACTION = 10
    }
}
