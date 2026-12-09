package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopSelectable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val ControlWidth = 170.dp
private val ControlHeight = 38.dp
private val ControlRadius = 12.dp
private val ControlPadding = 3.dp
private val SegmentGap = 2.dp
private val SegmentRadius = 9.dp
private val SegmentElevation = 1.dp

// On glass, the rail is a light grey veil so that the backdrop shows through it.
private const val GLASS_RAIL_ALPHA = 0.08f

/**
 * A choice between two short [options] that fits on the right of a [TiopSettingsRow], such as « Classique · Verre »:
 * a grey rail of 170 × 38 dp where the [selected] segment is white and raised. Touching a segment selects it at once
 * with [onSelect].
 */
@Composable
fun TiopInlineSegmentedControl(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = TiopTheme.palette
    val glass = TiopTheme.style == TiopStyle.Glass
    val rail = if (glass) palette.ink.copy(alpha = GLASS_RAIL_ALPHA) else palette.surfaceMuted
    Row(
        modifier = modifier
            .width(ControlWidth)
            .height(ControlHeight)
            .background(rail, RoundedCornerShape(ControlRadius))
            .padding(ControlPadding)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(SegmentGap),
    ) {
        options.forEachIndexed { index, option ->
            val active = index == selected
            val shape = RoundedCornerShape(SegmentRadius)
            val raised = if (active) {
                Modifier.shadow(elevation = SegmentElevation, shape = shape).background(palette.surface, shape)
            } else {
                Modifier
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(ControlHeight - ControlPadding * 2)
                    .then(raised)
                    .clip(shape)
                    .tiopSelectable(selected = active, role = Role.RadioButton, onClick = { onSelect(index) }),
                contentAlignment = Alignment.Center,
            ) {
                val text = TiopTheme.type.subtitle
                Text(
                    text = option,
                    style = if (active) text.copy(fontWeight = FontWeight.SemiBold) else text,
                    color = if (active) palette.ink else TiopTheme.inkMuted,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TiopInlineSegmentedControlPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopInlineSegmentedControl(
                options = listOf("Classique", "Verre"),
                selected = 0,
                onSelect = {},
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
