package com.tiop.core.design.backdrop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.tooling.preview.Preview
import com.tiop.core.design.theme.TiopTheme

// The colour fills the top of the screen, then fades to white by three quarters of its height.
private const val TINT_END = 0.38f
private const val WHITE_FROM = 0.78f

// The two large circles of the strong colour, and the white glow behind the mascot, as in the mockups.
private const val BIG_CIRCLE_ALPHA = 0.12f
private const val SIDE_CIRCLE_ALPHA = 0.09f
private const val GLOW_X = 195f
private const val GLOW_Y = 130f
private const val GLOW_RADIUS = 141f
private const val GLOW_CORE_ALPHA = 0.95f
private const val GLOW_MIDDLE = 0.4f
private const val GLOW_MIDDLE_ALPHA = 0.6f
private const val GLOW_EDGE = 0.7f
private const val DOODLE_STROKE = 1.6f
private const val DOODLE_GRID = 24f
private const val DOT_RADIUS = 0.8f
private const val CONFETTI_DOT_ALPHA = 0.7f
private const val CONFETTI_STRIP_ALPHA = 0.75f

// Quiet, behind every screen: the soft colour down to three quarters of the screen, the circles and the lines half as
// strong as on « Bienvenue ».
private const val QUIET_WHITE_FROM = 0.75f
private const val QUIET_ALPHA = 0.55f

/**
 * The backdrop of the screens that would be too white, such as « Bienvenue »: the soft colour of [tone] at the top
 * fading to white, two large pale circles, a white glow behind the mascot, foods drawn in a line in the colour of
 * [tone], and [confetti] around the mascot. [quiet] keeps the colour, the circles and the foods, these half as strong,
 * without the glow nor the confetti, to sit behind every screen. It is drawn on a frame of 390 × 844 and stretched
 * to the screen.
 */
@Composable
fun TiopDoodleBackdrop(
    tone: DoodleTone,
    modifier: Modifier = Modifier,
    confetti: Boolean = true,
    quiet: Boolean = false,
) {
    val palette = TiopTheme.palette
    val (soft, strong) = when (tone) {
        DoodleTone.Green -> palette.greenSoft to palette.green
        DoodleTone.Amber -> palette.amberSoft to palette.amber
        DoodleTone.Blue -> palette.blueSoft to palette.blue
    }
    val white = palette.surface
    val paths = remember { DoodleLayout.doodles.map { PathParser().parsePathString(it.path).toPath() } }
    Canvas(modifier = modifier.fillMaxSize()) {
        if (quiet) {
            drawRect(
                brush = Brush.verticalGradient(0f to soft, QUIET_WHITE_FROM to white),
            )
        } else {
            drawRect(brush = Brush.verticalGradient(0f to soft, TINT_END to soft, WHITE_FROM to white))
        }
        scale(
            scaleX = size.width / DoodleLayout.WIDTH,
            scaleY = size.height / DoodleLayout.HEIGHT,
            pivot = Offset.Zero,
        ) {
            val doodleAlpha = if (quiet) QUIET_ALPHA else 1f
            if (quiet) {
                drawCircles(strong = strong.copy(alpha = QUIET_ALPHA), soft = soft)
            } else {
                drawFullDecor(strong = strong, soft = soft)
            }
            DoodleLayout.doodles.forEachIndexed { index, doodle ->
                drawDoodle(doodle = doodle, path = paths[index], color = strong.copy(alpha = doodleAlpha))
            }
            if (confetti && !quiet) DoodleLayout.confetti.forEach { drawConfetti(it) }
        }
    }
}

/** Draws the circles and the white glow behind the mascot, which only the full backdrop has. */
private fun DrawScope.drawFullDecor(strong: Color, soft: Color) {
    drawCircles(strong = strong, soft = soft)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color.White.copy(alpha = GLOW_CORE_ALPHA),
            GLOW_MIDDLE to Color.White.copy(alpha = GLOW_MIDDLE_ALPHA),
            GLOW_EDGE to Color.Transparent,
            center = Offset(GLOW_X, GLOW_Y),
            radius = GLOW_RADIUS,
        ),
        radius = GLOW_RADIUS,
        center = Offset(GLOW_X, GLOW_Y),
    )
}

/**
 * Draws the two large circles of the [strong] colour, as transparent as it is, at the top, and two of the [soft] one
 * at the bottom.
 */
@Suppress("MagicNumber")
private fun DrawScope.drawCircles(strong: Color, soft: Color) {
    drawCircle(
        color = strong.copy(alpha = strong.alpha * BIG_CIRCLE_ALPHA),
        radius = 115f,
        center = Offset(45f, 55f),
    )
    drawCircle(
        color = strong.copy(alpha = strong.alpha * SIDE_CIRCLE_ALPHA),
        radius = 100f,
        center = Offset(370f, 250f),
    )
    drawCircle(color = soft, radius = 90f, center = Offset(40f, 824f))
    drawCircle(color = soft, radius = 55f, center = Offset(375f, 699f))
}

/** Draws one [doodle], whose line is [path], in [color] made as transparent as the doodle asks. */
private fun DrawScope.drawDoodle(doodle: Doodle, path: Path, color: Color) {
    val unit = doodle.size / DOODLE_GRID
    translate(left = doodle.x, top = doodle.y) {
        rotate(degrees = doodle.rotation, pivot = Offset(doodle.size / 2, doodle.size / 2)) {
            scale(scale = unit, pivot = Offset.Zero) {
                val ink = color.copy(alpha = color.alpha * doodle.alpha)
                drawPath(
                    path = path,
                    color = ink,
                    style = Stroke(width = DOODLE_STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                doodle.dot?.let { (x, y) -> drawCircle(color = ink, radius = DOT_RADIUS, center = Offset(x, y)) }
            }
        }
    }
}

/** Draws one piece of [confetti]: a dot, or a strip with rounded ends. */
private fun DrawScope.drawConfetti(confetti: Confetti) {
    val strip = confetti.height != confetti.width
    val color = confetti.color.copy(alpha = if (strip) CONFETTI_STRIP_ALPHA else CONFETTI_DOT_ALPHA)
    val center = Offset(confetti.x + confetti.width / 2, confetti.y + confetti.height / 2)
    rotate(degrees = confetti.rotation, pivot = center) {
        drawRoundRect(
            color = color,
            topLeft = Offset(confetti.x, confetti.y),
            size = Size(confetti.width, confetti.height),
            cornerRadius = CornerRadius(if (strip) 2f else confetti.width / 2),
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun TiopDoodleBackdropQuietPreview() {
    TiopTheme { TiopDoodleBackdrop(tone = DoodleTone.Green, quiet = true) }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun TiopDoodleBackdropPreview() {
    TiopTheme { TiopDoodleBackdrop(tone = DoodleTone.Green) }
}
