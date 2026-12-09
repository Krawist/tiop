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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.pressScale
import com.tiop.core.design.interaction.rememberPress
import com.tiop.core.design.interaction.tiopSelectable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val ChipHeight = 36.dp
private val ChipPadding = 14.dp

/**
 * One filter of a list, such as « Rapide »; one is active per row. A 36 dp pill: the [selected] one filled with ink,
 * the others on the surface of the style. A row of them scrolls sideways rather than wrapping.
 */
@Composable
fun TiopFilterChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val press = rememberPress()
    val select = Modifier.tiopSelectable(selected = selected, source = press, onClick = onClick)
    if (selected) {
        Box(
            modifier = modifier.pressScale(
                press,
            ).height(ChipHeight).clip(CircleShape).background(palette.ink).then(select),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = TiopTheme.type.label.copy(fontSize = TiopTheme.type.bodySmall.fontSize),
                color = palette.surface,
                modifier = Modifier.padding(horizontal = ChipPadding),
            )
        }
    } else {
        GlassSurface(
            shape = CircleShape,
            modifier = modifier.pressScale(press).height(ChipHeight),
            blur = false,
            interaction = select,
        ) {
            Box(modifier = Modifier.height(ChipHeight), contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = TiopTheme.type.bodySmall,
                    color = palette.ink,
                    modifier = Modifier.padding(horizontal = ChipPadding),
                )
            }
        }
    }
}

@Preview
@Composable
private fun TiopFilterChipPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                TiopFilterChip(label = "Tout", selected = true, onClick = {})
                TiopFilterChip(label = "Rapide", selected = false, onClick = {})
                TiopFilterChip(label = "Sucré", selected = false, onClick = {})
            }
        }
    }
}
