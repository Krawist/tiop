package com.tiop.core.design.mascot

import androidx.compose.ui.geometry.Offset

/**
 * Everything that sets how the mascot is drawn at one moment; lengths are in units of its 120-unit square.
 *
 * @property colors Its colours.
 * @property face Its expression.
 * @property eyebrow Whether one eyebrow is raised, above the right eye.
 * @property leftLook How far the left pupil moves from the centre of its eye.
 * @property rightLook How far the right pupil moves from the centre of its eye.
 * @property eyesOpen How open the eyes are, from 1 (open) to about 0 (closed), for a blink.
 * @property lidLift How high the rim is lifted, with a slight tilt, as by the steam of a cooking pot.
 * @property stir How far the right handle has gone to stir, from 0 (in place) to 1 (in the pot).
 * @property steam Where the puffs of steam are in their rise, from 0 to 1; `null` for no steam.
 * @property breath How much the whole pot is grown, 1 for its size.
 * @property wave How far the right handle is raised to wave, from 0 (in place) to 1 (up).
 * @property hop How high the whole pot is lifted, in units, for a hop.
 */
internal data class MascotPose(
    val colors: MascotColors,
    val face: MascotFace,
    val eyebrow: Boolean = false,
    val leftLook: Offset = Offset.Zero,
    val rightLook: Offset = Offset.Zero,
    val eyesOpen: Float = 1f,
    val lidLift: Float = 0f,
    val stir: Float = 0f,
    val steam: Float? = null,
    val breath: Float = 1f,
    val wave: Float = 0f,
    val hop: Float = 0f,
)
