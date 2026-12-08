package com.tiop.core.design.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle

private val OptionMinHeight = 56.dp
private val OptionHorizontalPadding = 14.dp
private val ControlSize = 22.dp
private val ControlStroke = 2.dp
private val ControlDot = 6.dp
private val BoxRadius = 7.dp

// The check of a ticked box, as fractions of the box: from the left, down to the bottom middle, up to the top right.
private val CheckPoints = listOf(0.28f to 0.52f, 0.44f to 0.68f, 0.74f to 0.36f)

// A selected option is terracotta at 8 % in the Classic style; a disabled one is faded to 45 %.
private const val CLASSIC_SELECTED_ALPHA = 0.08f
private const val DISABLED_ALPHA = 0.45f

/**
 * One row of a choice sheet: the [option]'s title and subtitle, and a control on the right, filled when the option is
 * [selected]. The whole row is the touch target.
 *
 * @param multiple Whether several options can be ticked: the control is then a square box instead of a ring.
 */
@Composable
fun <T> TiopSelectOption(
    option: SelectOption<T>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    val background = when {
        !selected -> Color.Transparent
        TiopTheme.style == TiopStyle.Glass -> palette.glassSelected
        else -> palette.terracotta.copy(alpha = CLASSIC_SELECTED_ALPHA)
    }
    val shape = RoundedCornerShape(TiopRadius.small)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = OptionMinHeight)
            .alpha(if (option.enabled) 1f else DISABLED_ALPHA)
            .clip(shape)
            .background(background, shape)
            .selectable(
                selected = selected,
                enabled = option.enabled,
                role = if (multiple) Role.Checkbox else Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = OptionHorizontalPadding, vertical = TiopSpacing.space2),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = option.title, style = if (selected) type.rowStrong else type.row, color = palette.ink)
            option.subtitle?.let { Text(text = it, style = type.subtitle, color = TiopTheme.inkMuted) }
        }
        if (multiple) {
            CheckControl(selected = selected, color = palette.terracottaStrong)
        } else {
            RadioControl(selected = selected, color = palette.terracottaStrong)
        }
    }
}

/** Draws a ring of [color], with a dot in its centre when [selected]. */
@Composable
private fun RadioControl(selected: Boolean, color: Color) {
    Canvas(modifier = Modifier.size(ControlSize)) {
        val stroke = ControlStroke.toPx()
        if (selected) {
            drawCircle(color = color)
            drawCircle(color = Color.White, radius = ControlDot.toPx() / 2)
        } else {
            drawCircle(color = color, radius = (size.minDimension - stroke) / 2, style = Stroke(width = stroke))
        }
    }
}

/** Draws a square box of [color], filled with a white check when [selected]. */
@Composable
private fun CheckControl(selected: Boolean, color: Color) {
    Canvas(modifier = Modifier.size(ControlSize)) {
        val stroke = ControlStroke.toPx()
        val radius = CornerRadius(BoxRadius.toPx())
        if (selected) {
            drawRoundRect(color = color, cornerRadius = radius)
            val check = Path().apply {
                CheckPoints.forEachIndexed { index, (x, y) ->
                    if (index == 0) moveTo(size.width * x, size.height * y) else lineTo(size.width * x, size.height * y)
                }
            }
            drawPath(path = check, color = Color.White, style = Stroke(width = stroke, cap = StrokeCap.Round))
        } else {
            drawRoundRect(
                color = color,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                cornerRadius = radius,
                style = Stroke(width = stroke),
            )
        }
    }
}
