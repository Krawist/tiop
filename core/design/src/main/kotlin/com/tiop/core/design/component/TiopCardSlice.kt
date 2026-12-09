package com.tiop.core.design.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.design.theme.glassColors

// The border of a card, as the Kit's glass surfaces draw it.
private val SliceBorderWidth = 1.dp

/**
 * One row of a [TiopCard] drawn on its own, for a long list where each row is an element of a lazy list: the rows of
 * one card follow each other without space and look like a single card. [first] rounds the top corners, [last] the
 * bottom ones.
 */
@Composable
fun TiopCardSlice(
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = TiopTheme.palette.glassColors(TiopTheme.style)
    val radius = TiopRadius.medium
    val shape = RoundedCornerShape(
        topStart = if (first) radius else 0.dp,
        topEnd = if (first) radius else 0.dp,
        bottomStart = if (last) radius else 0.dp,
        bottomEnd = if (last) radius else 0.dp,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .drawBehind {
                val corner = radius.toPx()
                val stroke = SliceBorderWidth.toPx()
                // The border of the whole card goes past the row's open sides, where the clip cuts it: only the sides
                // of the card show there, and its rounded corners only on the first and the last row.
                val above = if (first) 0f else corner * 2
                val below = if (last) 0f else corner * 2
                drawRect(color = colors.fill)
                drawRoundRect(
                    color = colors.border,
                    topLeft = Offset(stroke / 2, stroke / 2 - above),
                    size = Size(size.width - stroke, size.height + above + below - stroke),
                    cornerRadius = CornerRadius(corner - stroke / 2),
                    style = Stroke(width = stroke),
                )
            },
        content = content,
    )
}
