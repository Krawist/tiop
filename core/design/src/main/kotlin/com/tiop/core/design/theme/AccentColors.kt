package com.tiop.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The accent of the screens, taken from the colour of the mascot's mood: leaf, plantain, tomato or indigo.
 *
 * @property fill Strong colour: fills, icons, the mascot's body.
 * @property soft Light background of cards and badges.
 * @property ink Text of the accent colour, on the screen background and on [soft].
 */
@Immutable
data class AccentColors(val fill: Color, val soft: Color, val ink: Color)
