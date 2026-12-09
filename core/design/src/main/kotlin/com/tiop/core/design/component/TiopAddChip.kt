package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val BorderWidth = 1.dp
private val DashLength = 4.dp
private val DashGap = 3.dp
private val IconGap = 4.dp

/**
 * Adds one more item to a list of chips, such as a food to keep out: a pill of 34 dp with a dashed green border, a
 * plus and its [text]. A touch calls [onClick].
 */
@Composable
fun TiopAddChip(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = TiopTheme.palette.greenStrong
    Row(
        modifier = modifier
            .height(FoodChipHeight)
            .clip(CircleShape)
            .drawBehind {
                val inset = BorderWidth.toPx() / 2
                val dash = floatArrayOf(DashLength.toPx(), DashGap.toPx())
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x = inset, y = inset),
                    size = Size(width = size.width - inset * 2, height = size.height - inset * 2),
                    cornerRadius = CornerRadius(size.height / 2),
                    style = Stroke(width = BorderWidth.toPx(), pathEffect = PathEffect.dashPathEffect(dash)),
                )
            }
            .tiopClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = FoodChipPadding),
        horizontalArrangement = Arrangement.spacedBy(IconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(FoodChipIconSize),
        )
        Text(
            text = text,
            style = TiopTheme.type.label.copy(fontSize = TiopTheme.type.bodySmall.fontSize),
            color = color,
        )
    }
}

@Preview
@Composable
private fun TiopAddChipPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopAddChip(text = "Ajouter", onClick = {}, modifier = Modifier.padding(TiopSpacing.space4))
        }
    }
}
