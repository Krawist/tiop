// The drawing copies the coordinates of the logo artifact, on a square of 120 units: naming each would hide the shape.
@file:Suppress("MagicNumber")

package com.tiop.core.design.mascot

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified

// The ring around the eyes of a white mascot, in units.
private const val EYE_OUTLINE = 1.5f

// A waving handle turns up by this much; happy eyes are drawn this thick.
private const val WAVE_DEGREES = 110f
private const val JOY_WIDTH = 4f

/** Width and height of the square the mascot is drawn on. */
internal const val MASCOT_UNITS = 120f

private const val LEFT_EYE_X = 42f
private const val RIGHT_EYE_X = 78f
private const val EYE_Y = 40f
private const val LINE_WIDTH = 3.5f
private const val HANDLE_WIDTH = 7f

/** Draws the mascot in [pose], scaled from its 120-unit square to the size of this drawing. */
internal fun DrawScope.drawMascot(pose: MascotPose) {
    scale(scale = size.minDimension / MASCOT_UNITS, pivot = Offset.Zero) {
        translate(top = -pose.hop) {
            scale(scale = pose.breath, pivot = Offset(MASCOT_UNITS / 2, MASCOT_UNITS / 2)) {
                drawHandles(pose)
                drawBody(pose)
                drawLid(pose)
                drawEyes(pose)
                drawMouth(pose)
                pose.steam?.let { drawSteam(it, pose) }
            }
        }
    }
}

/** Draws the two curled handles; the right one leaves its place to stir as [MascotPose.stir] grows. */
private fun DrawScope.drawHandles(pose: MascotPose) {
    val handle = Stroke(width = HANDLE_WIDTH, cap = StrokeCap.Round)
    drawPath(
        path = curve(Offset(18f, 62f), Offset(4f, 62f), Offset(4f, 82f), Offset(18f, 82f)),
        pose.colors.body,
        style = handle,
    )
    // Stirring, the handle goes up and over the pot, turned towards it, then comes back.
    translate(left = -40f * pose.stir, top = -32f * pose.stir) {
        // Waving, the handle turns up around its top end.
        rotate(
            degrees = -120f * pose.stir - WAVE_DEGREES * pose.wave,
            pivot = Offset(102f, 62f + 10f * (1 - pose.wave)),
        ) {
            drawPath(
                path = curve(Offset(102f, 62f), Offset(116f, 62f), Offset(116f, 82f), Offset(102f, 82f)),
                color = pose.colors.body,
                style = handle,
            )
        }
    }
}

/** Draws the body of the pot. */
private fun DrawScope.drawBody(pose: MascotPose) {
    val body = Path().apply {
        moveTo(18f, 56f)
        lineTo(102f, 56f)
        lineTo(102f, 74f)
        quadraticTo(102f, 106f, 60f, 106f)
        quadraticTo(18f, 106f, 18f, 74f)
        close()
    }
    drawPath(path = body, color = pose.colors.body)
}

/** Draws the rim, lifted and slightly tilted by [MascotPose.lidLift]. */
private fun DrawScope.drawLid(pose: MascotPose) {
    translate(top = -pose.lidLift) {
        rotate(degrees = -pose.lidLift / 2, pivot = Offset(60f, 55f)) {
            drawRoundRect(
                color = pose.colors.lid,
                topLeft = Offset(12f, 50f),
                size = Size(96f, 10f),
                cornerRadius = CornerRadius(5f),
            )
        }
    }
}

/** Draws the eyes: closed arcs when asleep, else the whites and pupils looking where the pose says, and the eyebrow. */
private fun DrawScope.drawEyes(pose: MascotPose) {
    drawCircle(color = pose.colors.body, radius = 15f, center = Offset(LEFT_EYE_X, EYE_Y))
    drawCircle(color = pose.colors.body, radius = 15f, center = Offset(RIGHT_EYE_X, EYE_Y))
    val line = Stroke(width = LINE_WIDTH, cap = StrokeCap.Round)
    if (pose.face == MascotFace.Happy) {
        // Two arcs of joy, in the colour of the whites, closed on the body.
        val joy = Stroke(width = JOY_WIDTH, cap = StrokeCap.Round)
        drawPath(
            path = arc(Offset(35f, 42f), Offset(42f, 34f), Offset(49f, 42f)),
            color = pose.colors.eyeWhite,
            style = joy,
        )
        drawPath(
            path = arc(Offset(71f, 42f), Offset(78f, 34f), Offset(85f, 42f)),
            color = pose.colors.eyeWhite,
            style = joy,
        )
    } else if (pose.face == MascotFace.Asleep) {
        drawPath(
            path = arc(Offset(34f, 41f), Offset(42f, 47f), Offset(50f, 41f)),
            color = pose.colors.mouth,
            style = line,
        )
        drawPath(
            path = arc(Offset(70f, 41f), Offset(78f, 47f), Offset(86f, 41f)),
            color = pose.colors.mouth,
            style = line,
        )
    } else {
        // The pupils rest a little low, look up when thinking, and lower when something is missing.
        val rest = when {
            pose.face == MascotFace.Thinking -> Offset(3f, -4f)
            pose.eyebrow -> Offset(0f, 2f)
            else -> Offset(0f, 1f)
        }
        drawEye(x = LEFT_EYE_X, look = rest + pose.leftLook, pose = pose)
        drawEye(x = RIGHT_EYE_X, look = rest + pose.rightLook, pose = pose)
    }
    if (pose.eyebrow) {
        drawPath(
            path = arc(Offset(68f, 18f), Offset(78f, 10f), Offset(90f, 16f)),
            color = pose.colors.pupil,
            style = line,
        )
    }
}

/** Draws one open eye at [x], its pupil moved by [look] and squashed by the blink of the [pose]. */
private fun DrawScope.drawEye(x: Float, look: Offset, pose: MascotPose) {
    scale(scaleX = 1f, scaleY = pose.eyesOpen, pivot = Offset(x, EYE_Y)) {
        drawCircle(color = pose.colors.eyeWhite, radius = 9f, center = Offset(x, EYE_Y))
        pose.colors.eyeOutline.takeIf { it.isSpecified }?.let {
            drawCircle(color = it, radius = 9f, center = Offset(x, EYE_Y), style = Stroke(width = EYE_OUTLINE))
        }
        drawCircle(color = pose.colors.pupil, radius = 4.5f, center = Offset(x, EYE_Y) + look)
    }
}

/** Draws the mouth of the face. */
private fun DrawScope.drawMouth(pose: MascotPose) {
    val mouth = when (pose.face) {
        MascotFace.Smile -> arc(Offset(50f, 84f), Offset(60f, 92f), Offset(70f, 84f))
        MascotFace.BigSmile, MascotFace.Happy -> arc(Offset(46f, 82f), Offset(60f, 96f), Offset(74f, 82f))
        MascotFace.Thinking -> arc(Offset(54f, 86f), Offset(62f, 84f), Offset(68f, 88f))
        MascotFace.Flat -> arc(Offset(50f, 87f), Offset(60f, 87f), Offset(70f, 87f))
        MascotFace.Asleep -> arc(Offset(54f, 85f), Offset(60f, 89f), Offset(66f, 85f))
    }
    drawPath(path = mouth, color = pose.colors.mouth, style = Stroke(width = LINE_WIDTH, cap = StrokeCap.Round))
}

/** Draws two puffs of steam above the pot, at [rise] of their way up: they appear, rise and fade. */
private fun DrawScope.drawSteam(rise: Float, pose: MascotPose) {
    listOf(Triple(52f, 18f, 4f) to rise, Triple(68f, 14f, 3f) to (rise + 0.5f) % 1f).forEach { (puff, progress) ->
        val (x, y, radius) = puff
        val alpha = if (progress < 0.3f) progress / 0.3f else (1f - progress) / 0.7f
        drawCircle(
            color = pose.colors.steam.copy(alpha = alpha.coerceIn(0f, 1f)),
            radius = radius,
            center = Offset(x, y + 8f - 22f * progress),
        )
    }
}

/** Returns a curve from [start] to [end], bent towards [control]. */
private fun arc(start: Offset, control: Offset, end: Offset) = Path().apply {
    moveTo(start.x, start.y)
    quadraticTo(control.x, control.y, end.x, end.y)
}

/** Returns a curve from [start] to [end], bent by [first] and [second]. */
private fun curve(start: Offset, first: Offset, second: Offset, end: Offset) = Path().apply {
    moveTo(start.x, start.y)
    cubicTo(first.x, first.y, second.x, second.y, end.x, end.y)
}
