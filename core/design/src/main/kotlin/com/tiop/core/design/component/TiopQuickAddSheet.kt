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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.mascot.TiopMascot
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Mood
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassSurface

private val MainHeight = 84.dp
private val MainRadius = 20.dp
private val MainElevation = 6.dp
private val MascotBadge = 60.dp
private val MascotSize = 50.dp
private val BadgeRadius = 16.dp
private val TileHeight = 92.dp
private val TileRadius = 18.dp
private val TileIconBox = 40.dp
private val TileIconRadius = 12.dp
private val IconSize = 22.dp

// The detail of the main action, a little lighter than its label.
private const val MAIN_DETAIL_ALPHA = 0.9f

/**
 * « Ajouter », the sheet the « + » of the bottom bar opens: first the [main] action, « J'ai mangé », full width in
 * green with Tiop on a white badge, then the other [tiles] two by two. Each action closes the sheet ([onDismiss])
 * before opening its screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiopQuickAddSheet(title: String, main: ActionTile, tiles: List<ActionTile>, onDismiss: () -> Unit) {
    TiopBottomSheet(title = title, onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
            MainAction(tile = main, onDismiss = onDismiss)
            tiles.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3)) {
                    pair.forEach { tile -> Tile(tile = tile, onDismiss = onDismiss, modifier = Modifier.weight(1f)) }
                    // An odd tile keeps the width of half the sheet.
                    if (pair.size == 1) Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** Draws the main action [tile]: green, Tiop on a white badge, its label and detail, and a chevron. */
@Composable
private fun MainAction(tile: ActionTile, onDismiss: () -> Unit) {
    val palette = TiopTheme.palette
    val shape = RoundedCornerShape(MainRadius)
    val press = rememberPress()
    Row(
        modifier = Modifier
            .pressScale(press)
            .fillMaxWidth()
            .heightIn(min = MainHeight)
            .shadow(elevation = MainElevation, shape = shape, spotColor = palette.greenStrong)
            .clip(shape)
            .background(palette.greenStrong)
            .tiopClickable(role = Role.Button, source = press) {
                onDismiss()
                tile.onClick()
            }
            .padding(
                start = TiopSpacing.space3,
                end = TiopSpacing.space4,
                top = TiopSpacing.space3,
                bottom = TiopSpacing.space3,
            ),
        horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(MascotBadge).background(Color.White, RoundedCornerShape(BadgeRadius)),
            contentAlignment = Alignment.Center,
        ) {
            TiopMascot(mood = Mood.Balanced, size = MascotSize, contentDescription = null)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = tile.label, style = TiopTheme.type.fab, color = palette.onGreenStrong)
            tile.detail?.let {
                Text(
                    text = it,
                    style = TiopTheme.type.subtitle,
                    color = palette.onGreenStrong.copy(alpha = MAIN_DETAIL_ALPHA),
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = palette.onGreenStrong,
            modifier = Modifier.size(IconSize),
        )
    }
}

/** Draws one secondary [tile]: its icon in a grey square, its label and its detail, aligned to the start. */
@Composable
private fun Tile(tile: ActionTile, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val shape = RoundedCornerShape(TileRadius)
    val elevation = if (TiopTheme.style == TiopStyle.Classic) 1.dp else 0.dp
    val press = rememberPress()
    GlassSurface(shape = shape, modifier = modifier.pressScale(press), blur = false, elevation = elevation) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = TileHeight)
                .tiopClickable(role = Role.Button, source = press) {
                    onDismiss()
                    tile.onClick()
                }
                .padding(TiopSpacing.space3),
            verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
        ) {
            Box(
                modifier = Modifier.size(
                    TileIconBox,
                ).clip(RoundedCornerShape(TileIconRadius)).background(palette.surfaceMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(tile.icon),
                    contentDescription = null,
                    tint = palette.greenStrong,
                    modifier = Modifier.size(IconSize),
                )
            }
            Column {
                Text(text = tile.label, style = TiopTheme.type.rowStrong, color = palette.ink)
                tile.detail?.let { Text(text = it, style = TiopTheme.type.caption, color = TiopTheme.inkMuted) }
            }
        }
    }
}
