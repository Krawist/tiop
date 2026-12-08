package com.tiop.core.design.component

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val ChipHeight = 32.dp
private val ChipPadding = 12.dp

/**
 * A piece of information in a row of pills, never touched, such as an ingredient of a step in the cooking mode: a
 * 32 dp pill on the surface of the style, 13 sp text.
 */
@Composable
fun TiopInfoChip(text: String, modifier: Modifier = Modifier) {
    GlassSurface(shape = CircleShape, modifier = modifier.height(ChipHeight), blur = false) {
        Box(
            modifier = Modifier.height(ChipHeight).padding(horizontal = ChipPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = TiopTheme.type.subtitle, color = TiopTheme.palette.ink, maxLines = 1)
        }
    }
}

@Preview
@Composable
private fun TiopInfoChipPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                TiopInfoChip(text = "1 boîte de thon")
                TiopInfoChip(text = "1 poignée d'épinards")
            }
        }
    }
}
