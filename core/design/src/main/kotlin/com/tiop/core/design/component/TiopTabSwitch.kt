package com.tiop.core.design.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import io.github.krawist.design.glass.GlassSurface

private val RailPadding = 4.dp
private val TabHeight = 40.dp
private val SelectedElevation = 2.dp

// The capsule slides with a little bounce.
private const val SLIDE_DAMPING = 0.75f

/**
 * Two views of one tab, such as « Pour toi » and « Toutes les recettes »: a 48 dp pill. Classic: a grey rail and the
 * [selected] tab filled with ink. Glass: a glass rail and the selected tab white and raised. The filled capsule slides
 * from one tab to the other; [position] lets it follow a swipe between the pages, such as 0.5 halfway.
 */
@Composable
fun TiopTabSwitch(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    position: Float = selected.toFloat(),
) {
    val glass = TiopTheme.style == TiopStyle.Glass
    if (glass) {
        GlassSurface(shape = CircleShape, modifier = modifier.fillMaxWidth()) {
            Tabs(options = options, selected = selected, onSelect = onSelect, position = position, glass = true)
        }
    } else {
        Box(modifier = modifier.fillMaxWidth().background(TiopTheme.palette.track, CircleShape)) {
            Tabs(options = options, selected = selected, onSelect = onSelect, position = position, glass = false)
        }
    }
}

/**
 * Draws the capsule at [position], then the [options] side by side over it, the [selected] one in the ink the
 * [glass] style or the Classic one asks.
 */
@Composable
private fun Tabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit, position: Float, glass: Boolean) {
    val palette = TiopTheme.palette
    val shown by animateFloatAsState(
        targetValue = position,
        animationSpec = if (TiopTheme.motion.reduced) snap() else spring(dampingRatio = SLIDE_DAMPING),
        label = "capsule",
    )
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(RailPadding)) {
        val count = options.size.coerceAtLeast(1)
        val tabWidth = (maxWidth - RailPadding * (count - 1)) / count
        Box(
            modifier = Modifier
                .offset(x = (tabWidth + RailPadding) * shown)
                .width(tabWidth)
                .height(TabHeight)
                .then(if (glass) Modifier.shadow(SelectedElevation, CircleShape) else Modifier)
                .background(if (glass) palette.glassSelected else palette.ink, CircleShape),
        )
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(RailPadding),
        ) {
            options.forEachIndexed { index, option ->
                val active = index == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(TabHeight)
                        .clip(CircleShape)
                        .tiopSelectable(selected = active, role = Role.Tab, onClick = { onSelect(index) }),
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
