package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle

// A terracotta tint on the Glass backdrop, where the line colour would not show.
private const val GLASS_MEDIA_ALPHA = 0.16f

/**
 * The photo of a dish at [photoUrl], cropped to fill the [shape]. While it loads, when it fails or without a photo,
 * its place shows in the colour of the style: the line colour in the Classic style, a terracotta tint in the Glass
 * style.
 */
@Composable
fun TiopRecipeMedia(photoUrl: String?, shape: Shape, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val color = if (TiopTheme.style ==
        TiopStyle.Glass
    ) {
        palette.terracotta.copy(alpha = GLASS_MEDIA_ALPHA)
    } else {
        palette.line
    }
    Box(modifier = modifier.clip(shape).background(color)) {
        photoUrl?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}
