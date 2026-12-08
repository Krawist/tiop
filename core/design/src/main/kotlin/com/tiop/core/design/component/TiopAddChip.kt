package com.tiop.core.design.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopTheme

private val AddChipPadding = 14.dp
private val DashWidth = 1.dp
private val DashLength = 5.dp

/** Adds an item to a list of chips, such as a food to keep out: a pill with a dashed terracotta border. */
@Composable
fun TiopAddChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = TiopTheme.palette.terracottaStrong
    Box(
        modifier = modifier
            .height(ChipHeight)
            .clip(CircleShape)
            .drawBehind {
                val stroke = DashWidth.toPx()
                val dash = DashLength.toPx()
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(size.height / 2),
                    style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
                )
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AddChipPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TiopTheme.type.label.copy(fontSize = TiopTheme.type.bodySmall.fontSize),
            color = color,
        )
    }
}
