package com.tiop.core.design.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import com.tiop.core.design.backdrop.DoodleTone
import com.tiop.core.design.backdrop.TiopDoodleBackdrop
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.component.BackdropShape
import io.github.krawist.design.component.backdrop

// Shapes of the page « Essai glass »: amber at the top left, green on the right, green at the bottom left and
// blue at the bottom right. Radii are fractions of the width, measured on the 390 × 844 mockups.
private const val AMBER_ALPHA = 0.55f
private const val AMBER_X = 0.15f
private const val AMBER_Y = 0.10f
private const val AMBER_RADIUS = 0.96f
private const val GREEN_RIGHT_ALPHA = 0.45f
private const val GREEN_RIGHT_X = 0.90f
private const val GREEN_RIGHT_Y = 0.30f
private const val GREEN_RIGHT_RADIUS = 0.79f
private const val GREEN_LEFT_ALPHA = 0.35f
private const val GREEN_LEFT_X = 0.20f
private const val GREEN_LEFT_Y = 0.75f
private const val GREEN_LEFT_RADIUS = 0.81f
private const val BLUE_ALPHA = 0.30f
private const val BLUE_X = 0.85f
private const val BLUE_Y = 0.95f
private const val BLUE_RADIUS = 0.89f

/** The coloured shapes drawn behind the screens of the Glass style. */
@Composable
@ReadOnlyComposable
fun tiopBackdropShapes(): List<BackdropShape> {
    val palette = TiopTheme.palette
    return listOf(
        BackdropShape(
            color = palette.amber.copy(alpha = AMBER_ALPHA),
            x = AMBER_X,
            y = AMBER_Y,
            radius = AMBER_RADIUS,
        ),
        BackdropShape(
            color = palette.green.copy(alpha = GREEN_RIGHT_ALPHA),
            x = GREEN_RIGHT_X,
            y = GREEN_RIGHT_Y,
            radius = GREEN_RIGHT_RADIUS,
        ),
        BackdropShape(
            color = palette.green.copy(alpha = GREEN_LEFT_ALPHA),
            x = GREEN_LEFT_X,
            y = GREEN_LEFT_Y,
            radius = GREEN_LEFT_RADIUS,
        ),
        BackdropShape(
            color = palette.blue.copy(alpha = BLUE_ALPHA),
            x = BLUE_X,
            y = BLUE_Y,
            radius = BLUE_RADIUS,
        ),
    )
}

/**
 * Background of a glass screen, filling it: the coloured shapes in the Glass style; in the Classic style, the quiet
 * green foods of [TiopDoodleBackdrop] when [doodles] is set (behind the whole app), else nothing, where the white
 * background of the screen shows.
 */
@Composable
fun BoxScope.TiopBackdrop(doodles: Boolean = false) {
    when {
        TiopTheme.style == TiopStyle.Glass -> Box(Modifier.matchParentSize().backdrop(tiopBackdropShapes()))
        doodles -> TiopDoodleBackdrop(tone = DoodleTone.Green, modifier = Modifier.matchParentSize(), quiet = true)
        else -> Box(Modifier.fillMaxSize())
    }
}
