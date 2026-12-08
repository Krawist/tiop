package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle

// A terracotta tint on the Glass backdrop, where the line colour would not show.
private const val GLASS_MEDIA_ALPHA = 0.16f

/**
 * The photo of a dish in the [shape]. Until photos are loaded, its place in the colour of the style: the line colour in
 * the Classic style, a terracotta tint in the Glass style.
 */
@Composable
fun TiopRecipeMedia(shape: Shape, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val color = if (TiopTheme.style ==
        TiopStyle.Glass
    ) {
        palette.terracotta.copy(alpha = GLASS_MEDIA_ALPHA)
    } else {
        palette.line
    }
    Box(modifier = modifier.clip(shape).background(color))
}
