package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val TipRadius = 20.dp
private val TipPadding = 14.dp
private val IconTileSize = 40.dp
private val IconTileRadius = 12.dp
private val IconSize = 20.dp

// The label is set in capitals, slightly spaced.
private val LabelSpacing = 0.02.em

// On the Glass backdrop, the soft blue becomes a tint of the blue.
private const val GLASS_BLUE_ALPHA = 0.14f

/**
 * A short tip, such as « Le savais-tu ? »: a bulb on a blue tile, the [label] in capitals, the [text] of the tip, then
 * the [link] that says where it leads. Blue soft background. The whole card calls [onOpen].
 */
@Composable
fun TiopTipCard(label: String, text: String, link: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val shape = RoundedCornerShape(TipRadius)
    val background = if (TiopTheme.style == TiopStyle.Glass) {
        palette.blue.copy(alpha = GLASS_BLUE_ALPHA)
    } else {
        palette.blueSoft
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background, shape)
            .tiopClickable(role = Role.Button, onClick = onOpen)
            .padding(TipPadding),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
    ) {
        Box(
            modifier = Modifier.size(IconTileSize).background(palette.blue, RoundedCornerShape(IconTileRadius)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bulb),
                contentDescription = null,
                tint = palette.onGreenStrong,
                modifier = Modifier.size(IconSize),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1)) {
            Text(
                text = label.uppercase(),
                style = TiopTheme.type.pill.copy(fontWeight = FontWeight.SemiBold, letterSpacing = LabelSpacing),
                color = palette.blueInk,
            )
            Text(text = text, style = TiopTheme.type.bodySmall, color = palette.ink)
            Text(
                text = link,
                style = TiopTheme.type.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.blueInk,
            )
        }
    }
}

@Preview
@Composable
private fun TiopTipCardPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopTipCard(
                label = "Le savais-tu ?",
                text = "Les feuilles vertes comme le ndolé ou le folong apportent du fer.",
                link = "Pourquoi le fer compte",
                onOpen = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
