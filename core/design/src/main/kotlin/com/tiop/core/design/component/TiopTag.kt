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
private const val GLASS_PLANTAIN_ALPHA = 0.24f
private const val GLASS_LEAF_ALPHA = 0.18f
private const val GLASS_TOMATO_ALPHA = 0.16f
private const val GLASS_INDIGO_ALPHA = 0.16f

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
        TagTone.Plantain ->
            (if (glass) palette.plantain.copy(alpha = GLASS_PLANTAIN_ALPHA) else palette.plantainSoft) to
                palette.plantainInk
        TagTone.Leaf -> (if (glass) palette.leaf.copy(alpha = GLASS_LEAF_ALPHA) else palette.leafSoft) to
            palette.leafInk
        TagTone.Tomato ->
            (if (glass) palette.tomato.copy(alpha = GLASS_TOMATO_ALPHA) else palette.tomatoSoft) to palette.tomatoInk
        TagTone.Indigo ->
            (if (glass) palette.indigo.copy(alpha = GLASS_INDIGO_ALPHA) else palette.indigoSoft) to palette.indigoInk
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
                TiopTag(text = "Rapide", tone = TagTone.Plantain)
                TiopTag(text = "Tout est là", tone = TagTone.Leaf)
                TiopTag(text = "À acheter", tone = TagTone.Tomato)
                TiopTag(text = "Restes", tone = TagTone.Indigo)
            }
        }
    }
}
