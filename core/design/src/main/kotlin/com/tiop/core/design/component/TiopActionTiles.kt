package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val TileHeight = 96.dp
private val TileRadius = 18.dp
private val BadgeSize = 44.dp
private val IconSize = 22.dp
private val TileElevation = 1.dp

/**
 * The actions at the end of a page, as equal tiles side by side: each has its icon in a round badge, its label and
 * one line of detail. These actions are never text buttons.
 */
@Composable
fun TiopActionTiles(tiles: List<ActionTile>, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        tiles.forEach { tile -> Tile(tile = tile, modifier = Modifier.weight(1f)) }
    }
}

/** Draws one [tile]: its badge, its label and its detail, centred. */
@Composable
private fun Tile(tile: ActionTile, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val shape = RoundedCornerShape(TileRadius)
    val elevation = if (TiopTheme.style == TiopStyle.Classic) TileElevation else 0.dp
    val press = rememberPress()
    GlassSurface(shape = shape, modifier = modifier.pressScale(press), blur = false, elevation = elevation) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = TileHeight)
                .tiopClickable(role = Role.Button, source = press, onClick = tile.onClick)
                .padding(horizontal = TiopSpacing.space2, vertical = TiopSpacing.space3),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space1, Alignment.CenterVertically),
        ) {
            Box(
                modifier = Modifier.size(BadgeSize).background(palette.amberSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(tile.icon),
                    contentDescription = null,
                    tint = palette.greenStrong,
                    modifier = Modifier.size(IconSize),
                )
            }
            Text(text = tile.label, style = TiopTheme.type.tileLabel, color = palette.ink, maxLines = 1)
            tile.detail?.let {
                Text(
                    text = it,
                    style = TiopTheme.type.tileDetail,
                    color = TiopTheme.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TiopActionTilesPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopActionTiles(
                tiles = listOf(
                    ActionTile(icon = R.drawable.ic_open_link, label = "Source", detail = "YouTube", onClick = {}),
                    ActionTile(icon = R.drawable.ic_bookmark, label = "Collection", detail = "Rapide", onClick = {}),
                    ActionTile(icon = R.drawable.ic_share, label = "Partager", detail = "WhatsApp…", onClick = {}),
                ),
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
