package com.tiop.core.design.backdrop

/**
 * One food drawn in a line on [TiopDoodleBackdrop], placed on a frame of 390 × 844 units.
 *
 * @property size Its width and height, in units.
 * @property x Its left edge, in units.
 * @property y Its top edge, in units.
 * @property alpha How visible it is, from 0 to 1.
 * @property rotation Its tilt, in degrees.
 * @property path Its line, as an SVG `d` attribute on a grid of 24.
 * @property dot A filled dot on the same grid, such as a fish's eye; `null` for none.
 */
internal data class Doodle(
    val size: Float,
    val x: Float,
    val y: Float,
    val alpha: Float,
    val rotation: Float,
    val path: String,
    val dot: Pair<Float, Float>? = null,
)
