package com.tiop.core.design.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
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

private val RowMinHeight = 64.dp
private val TileSize = 40.dp
private val TileRadius = 12.dp
private val TileIconSize = 20.dp
private val ChevronSize = 18.dp
private val LineGap = 1.dp

/**
 * One row of a [TiopCard] led by an [icon] on a tile coloured by its [tone]: its [title], its [subtitle] under it, and
 * on the right a [value] such as a price, or a chevron when it opens a page. Separated from the next row by a divider
 * unless it is the [last] one. Touching the row calls [onClick].
 */
@Composable
fun TiopIconRow(
    @DrawableRes icon: Int,
    tone: TagTone,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    last: Boolean = true,
) {
    val (tile, ink) = tagColors(tone)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RowMinHeight)
                .tiopClickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = TiopSpacing.space4, vertical = TiopSpacing.space3),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(TileSize).background(tile, RoundedCornerShape(TileRadius)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.size(TileIconSize),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LineGap)) {
                Text(text = title, style = TiopTheme.type.rowStrong, color = TiopTheme.palette.ink)
                Text(text = subtitle, style = TiopTheme.type.subtitle, color = TiopTheme.inkMuted)
            }
            value?.let {
                Text(
                    text = it,
                    style = TiopTheme.type.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TiopTheme.palette.ink,
                    maxLines = 1,
                )
            } ?: Icon(
                painter = painterResource(R.drawable.ic_chevron),
                contentDescription = null,
                tint = TiopTheme.inkMuted,
                modifier = Modifier.size(ChevronSize),
            )
        }
        if (!last) CardDivider()
    }
}

@Preview
@Composable
private fun TiopIconRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopCard(modifier = Modifier.padding(TiopSpacing.space4)) {
                TiopIconRow(
                    icon = R.drawable.ic_leftover,
                    tone = TagTone.Amber,
                    title = "Ndolé · 1 portion",
                    subtitle = "À finir avant demain",
                    onClick = {},
                    last = false,
                )
                TiopIconRow(
                    icon = R.drawable.ic_pin,
                    tone = TagTone.Blue,
                    title = "Poisson braisé et folong",
                    subtitle = "Chez Mama Rose · 5 min à pied",
                    onClick = {},
                    value = "2 000 FCFA",
                )
            }
        }
    }
}
