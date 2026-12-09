package com.tiop.core.design.backdrop

import androidx.compose.ui.graphics.Color

/**
 * One piece of confetti on [TiopDoodleBackdrop], placed on a frame of 390 × 844 units.
 *
 * @property x Its left edge, in units.
 * @property y Its top edge, in units.
 * @property width Its width, in units.
 * @property height Its height, in units: a dot when it equals the width, a strip otherwise.
 * @property color Its colour, at 70 % for a dot and 75 % for a strip.
 * @property rotation Its tilt, in degrees.
 */
internal data class Confetti(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val color: Color,
    val rotation: Float = 0f,
)
