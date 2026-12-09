package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopSelectable
import com.tiop.core.design.theme.TiopRadius
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val ControlPadding = 4.dp
private val SegmentHeight = 40.dp
private val SegmentRadius = 12.dp

/**
 * One choice among 2 or 3 short [options], such as a portion or the meals per day: segments side by side in a surface
 * of the style, the [selected] one filled with ink. Touching a segment selects it at once with [onSelect].
 */
@Composable
fun TiopSegmentedControl(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    GlassSurface(shape = RoundedCornerShape(TiopRadius.medium), modifier = modifier.fillMaxWidth(), blur = false) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(ControlPadding).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ControlPadding),
        ) {
            options.forEachIndexed { index, option ->
                val active = index == selected
                val shape = RoundedCornerShape(SegmentRadius)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(SegmentHeight)
                        .clip(shape)
                        .background(if (active) palette.ink else Color.Transparent, shape)
                        .tiopSelectable(selected = active, role = Role.RadioButton, onClick = { onSelect(index) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option,
                        style = if (active) type.label.copy(fontSize = type.bodySmall.fontSize) else type.bodySmall,
                        color = if (active) palette.surface else TiopTheme.inkMuted,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TiopSegmentedControlPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopSegmentedControl(
                options = listOf("Petite", "Normale", "Grosse"),
                selected = 1,
                onSelect = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
