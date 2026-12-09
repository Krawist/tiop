package com.tiop.core.design.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle

private val TrackWidth = 48.dp
private val TrackHeight = 28.dp
private val ThumbSize = 24.dp
private val ThumbInset = 2.dp

/**
 * A switch, green when [checked]. It only draws: the row that holds it is the touch target, with `toggleable`, so that
 * TalkBack reads the row's text with the state.
 */
@Composable
fun TiopSwitch(checked: Boolean, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val off = if (TiopTheme.style == TiopStyle.Glass) palette.glassTrack else palette.line
    val track by animateColorAsState(targetValue = if (checked) palette.green else off, label = "switch track")
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) TrackWidth - ThumbSize - ThumbInset * 2 else 0.dp,
        label = "switch thumb",
    )
    Box(
        modifier = modifier
            .size(width = TrackWidth, height = TrackHeight)
            .background(track, CircleShape)
            .padding(ThumbInset),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(ThumbSize)
                .background(Color.White, CircleShape),
        )
    }
}
