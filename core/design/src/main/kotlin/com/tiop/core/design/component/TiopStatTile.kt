package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val TilePadding = 10.dp
private val LineGap = 2.dp

// Inside a glass card, the tile is white at 60 %, as the mockups draw it.
private const val GLASS_TILE_ALPHA = 0.6f

/**
 * A figure of a card, such as « 4/6 » meals with vegetables: the [value] in Outfit, coloured by [valueColor] when it
 * tells a state, above its [label]. Muted surface in the Classic style, white at 60 % in the Glass style.
 *
 * @param valueColor The colour of the [value], such as red for an alert; `null` for the ink of a plain figure.
 */
@Composable
fun TiopStatTile(value: String, label: String, modifier: Modifier = Modifier, valueColor: Color? = null) {
    val palette = TiopTheme.palette
    val background = if (TiopTheme.style == TiopStyle.Glass) {
        Color.White.copy(alpha = GLASS_TILE_ALPHA)
    } else {
        palette.surfaceMuted
    }
    Column(
        modifier = modifier
            .background(background, RoundedCornerShape(TiopRadius.medium))
            .padding(TilePadding)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(LineGap),
    ) {
        Text(text = value, style = TiopTheme.type.headline, color = valueColor ?: palette.ink, maxLines = 1)
        Text(text = label, style = TiopTheme.type.caption, color = TiopTheme.inkMuted)
    }
}

@Preview
@Composable
private fun TiopStatTilePreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                TiopStatTile(
                    value = "4/6",
                    label = "repas avec des légumes",
                    valueColor = TiopTheme.palette.greenInk,
                    modifier = Modifier.weight(1f),
                )
                TiopStatTile(
                    value = "3 j",
                    label = "sans légumes verts",
                    valueColor = TiopTheme.palette.redInk,
                    modifier = Modifier.weight(1f),
                )
                TiopStatTile(value = "5", label = "repas notés", modifier = Modifier.weight(1f))
            }
        }
    }
}
