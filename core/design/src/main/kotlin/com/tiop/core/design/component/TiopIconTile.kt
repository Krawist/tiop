package com.tiop.core.design.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

private val TileSize = 32.dp
private val TileRadius = 9.dp
private val IconSize = 18.dp

/** Draws the white [icon] on a square tile of 32 dp filled with [color], at the start of a settings row. */
@Composable
internal fun TiopIconTile(@DrawableRes icon: Int, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(TileSize).background(color, RoundedCornerShape(TileRadius)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(IconSize),
        )
    }
}
