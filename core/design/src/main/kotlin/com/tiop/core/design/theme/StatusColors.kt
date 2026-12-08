package com.tiop.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colours of one nutrient status. They do not follow the mood: a status means the same thing on every screen.
 *
 * @property background Soft background of a pill or a row; translucent in the Glass style.
 * @property text Text and icon drawn on [background].
 * @property strong Fill of a bar and colour of a lone icon.
 */
@Immutable
data class StatusColors(val background: Color, val text: Color, val strong: Color)
