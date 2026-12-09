package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val TagHeight = 28.dp
private val TagPadding = 10.dp

// On the Glass backdrop, the soft colours become tints of the strong ones, as the status pills do.
private const val GLASS_AMBER_ALPHA = 0.24f
private const val GLASS_GREEN_ALPHA = 0.18f
private const val GLASS_RED_ALPHA = 0.16f
private const val GLASS_BLUE_ALPHA = 0.16f

/**
 * Information about a dish or a place, such as « Tout est là »: a 28 dp pill coloured by its [tone], never touched.
 */
@Composable
fun TiopTag(text: String, tone: TagTone, modifier: Modifier = Modifier) {
    val (background, ink) = tagColors(tone)
    Box(
        modifier = modifier.height(TagHeight).background(background, CircleShape).padding(horizontal = TagPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = TiopTheme.type.pill, color = ink, maxLines = 1)
    }
}

/** Returns the background and the text colour of a tag of [tone] in the current style. */
@Composable
private fun tagColors(tone: TagTone): Pair<Color, Color> {
    val palette = TiopTheme.palette
    val glass = TiopTheme.style == TiopStyle.Glass
    return when (tone) {
        TagTone.Amber ->
            (if (glass) palette.amber.copy(alpha = GLASS_AMBER_ALPHA) else palette.amberSoft) to
                palette.amberInk
        TagTone.Green -> (if (glass) palette.green.copy(alpha = GLASS_GREEN_ALPHA) else palette.greenSoft) to
            palette.greenInk
        TagTone.Red ->
            (if (glass) palette.red.copy(alpha = GLASS_RED_ALPHA) else palette.redSoft) to palette.redInk
        TagTone.Blue ->
            (if (glass) palette.blue.copy(alpha = GLASS_BLUE_ALPHA) else palette.blueSoft) to palette.blueInk
    }
}

@Preview
@Composable
private fun TiopTagPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space1),
            ) {
                TiopTag(text = "Rapide", tone = TagTone.Amber)
                TiopTag(text = "Tout est là", tone = TagTone.Green)
                TiopTag(text = "À acheter", tone = TagTone.Red)
                TiopTag(text = "Restes", tone = TagTone.Blue)
            }
        }
    }
}
