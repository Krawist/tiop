package com.tiop.core.design.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.component.BackdropShape
import io.github.krawist.design.component.backdrop

// Shapes of the page « Essai glass »: plantain at the top left, terracotta on the right, leaf at the bottom left and
// indigo at the bottom right. Radii are fractions of the width, measured on the 390 × 844 mockups.
private const val PLANTAIN_ALPHA = 0.55f
private const val PLANTAIN_X = 0.15f
private const val PLANTAIN_Y = 0.10f
private const val PLANTAIN_RADIUS = 0.96f
private const val TERRACOTTA_ALPHA = 0.45f
private const val TERRACOTTA_X = 0.90f
private const val TERRACOTTA_Y = 0.30f
private const val TERRACOTTA_RADIUS = 0.79f
private const val LEAF_ALPHA = 0.35f
private const val LEAF_X = 0.20f
private const val LEAF_Y = 0.75f
private const val LEAF_RADIUS = 0.81f
private const val INDIGO_ALPHA = 0.30f
private const val INDIGO_X = 0.85f
private const val INDIGO_Y = 0.95f
private const val INDIGO_RADIUS = 0.89f

/** The coloured shapes drawn behind the screens of the Glass style. */
@Composable
@ReadOnlyComposable
fun tiopBackdropShapes(): List<BackdropShape> {
    val palette = TiopTheme.palette
    return listOf(
        BackdropShape(
            color = palette.plantain.copy(alpha = PLANTAIN_ALPHA),
            x = PLANTAIN_X,
            y = PLANTAIN_Y,
            radius = PLANTAIN_RADIUS,
        ),
        BackdropShape(
            color = palette.terracotta.copy(alpha = TERRACOTTA_ALPHA),
            x = TERRACOTTA_X,
            y = TERRACOTTA_Y,
            radius = TERRACOTTA_RADIUS,
        ),
        BackdropShape(color = palette.leaf.copy(alpha = LEAF_ALPHA), x = LEAF_X, y = LEAF_Y, radius = LEAF_RADIUS),
        BackdropShape(
            color = palette.indigo.copy(alpha = INDIGO_ALPHA),
            x = INDIGO_X,
            y = INDIGO_Y,
            radius = INDIGO_RADIUS,
        ),
    )
}

/**
 * Background of a glass screen, filling it: the coloured shapes in the Glass style, nothing in the Classic style,
 * where the flour background of the screen shows.
 */
@Composable
fun BoxScope.TiopBackdrop() {
    if (TiopTheme.style == TiopStyle.Glass) {
        Box(Modifier.matchParentSize().backdrop(tiopBackdropShapes()))
    } else {
        Box(Modifier.fillMaxSize())
    }
}
