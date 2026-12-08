package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val RailPadding = 4.dp
private val TabHeight = 40.dp
private val SelectedElevation = 2.dp

/**
 * Two views of one tab, such as « Pour toi » and « Toutes les recettes »: a 48 dp pill. Classic: a beige rail and the
 * [selected] tab filled with ink. Glass: a glass rail and the selected tab white and raised.
 */
@Composable
fun TiopTabSwitch(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val glass = TiopTheme.style == TiopStyle.Glass
    if (glass) {
        GlassSurface(shape = CircleShape, modifier = modifier.fillMaxWidth()) {
            Tabs(options = options, selected = selected, onSelect = onSelect, glass = true)
        }
    } else {
        Box(modifier = modifier.fillMaxWidth().background(TiopTheme.palette.track, CircleShape)) {
            Tabs(options = options, selected = selected, onSelect = onSelect, glass = false)
        }
    }
}

/** Draws the [options] side by side, the [selected] one filled as the [glass] style or the Classic one asks. */
@Composable
private fun Tabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit, glass: Boolean) {
    val palette = TiopTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth().padding(RailPadding).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(RailPadding),
    ) {
        options.forEachIndexed { index, option ->
            val active = index == selected
            val fill = when {
                !active -> Color.Transparent
                glass -> palette.glassSelected
                else -> palette.ink
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(TabHeight)
                    .then(if (active && glass) Modifier.shadow(SelectedElevation, CircleShape) else Modifier)
                    .clip(CircleShape)
                    .background(fill)
                    .selectable(selected = active, role = Role.Tab, onClick = { onSelect(index) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    style = TiopTheme.type.bodySmall.copy(fontWeight = if (active) FontWeight.SemiBold else null),
                    color = when {
                        !active -> TiopTheme.inkMuted
                        glass -> palette.ink
                        else -> palette.surface
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TiopTabSwitchPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopTabSwitch(
                options = listOf("Pour toi", "Toutes les recettes"),
                selected = 0,
                onSelect = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
