package com.tiop.core.design.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopSelectable
import com.tiop.core.design.theme.TiopMotion
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val BarHeight = 56.dp
private val BarPadding = 4.dp
private val BarBottom = 20.dp
private val BarElevation = 8.dp
private val TabGap = 2.dp
private val TabHeight = 48.dp
private val TabStart = 13.dp
private val SelectedTabEnd = 16.dp
private val LabelGap = 6.dp
private val IconSize = 22.dp
private val ActionGap = 10.dp

// The icons are drawn on a grid of 24 units, with lines of 1.75 units.
private const val ICON_GRID = 24f
private const val ICON_STROKE = 1.75f

// The selected tab opens in 380 ms, a little past its width; its colours change in 200 ms.
private const val OPEN_MILLIS = 380
private const val COLOR_MILLIS = 200

/**
 * Floating pill at the bottom of the tabs, centred and as wide as its tabs, 20 dp from the bottom, with an [action]
 * such as the « + » 10 dp to its right. A tab at rest shows its icon only; the selected one opens into a green
 * capsule with its icon filled and its label beside it. It is a glass surface in the Glass style and an opaque white
 * pill with a soft shadow in the Classic style.
 *
 * @param selectedTab Index of the selected tab in [tabs].
 */
@Composable
fun TiopBottomBar(
    tabs: List<BottomBarTab>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = BarBottom),
        horizontalArrangement = Arrangement.spacedBy(ActionGap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassSurface(
            shape = CircleShape,
            strong = true,
            elevation = BarElevation,
            modifier = Modifier.height(BarHeight),
        ) {
            Row(
                modifier = Modifier.padding(BarPadding).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(TabGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    Tab(tab = tab, selected = index == selectedTab, onClick = { onTabSelected(index) })
                }
            }
        }
        action()
    }
}

/** Draws one [tab]: its icon alone at rest, its filled icon and its label in a capsule when [selected]. */
@Composable
private fun Tab(tab: BottomBarTab, selected: Boolean, onClick: () -> Unit) {
    val palette = TiopTheme.palette
    val motion = TiopTheme.motion
    // Green on white in the Classic style; on glass, the white capsule of the selected surfaces.
    val glass = TiopTheme.style == TiopStyle.Glass
    val capsuleColor = if (glass) palette.glassSelected else palette.greenSoft
    val selectedInk = if (glass) palette.greenStrong else palette.greenInk
    val capsule by animateColorAsState(
        targetValue = if (selected) capsuleColor else Color.Transparent,
        animationSpec = motion.tween(COLOR_MILLIS),
        label = "capsule",
    )
    val ink by animateColorAsState(
        targetValue = if (selected) selectedInk else palette.inkMuted,
        animationSpec = motion.tween(COLOR_MILLIS),
        label = "ink",
    )
    val end by animateDpAsState(
        targetValue = if (selected) SelectedTabEnd else TabStart,
        animationSpec = motion.tween(OPEN_MILLIS, TiopMotion.Overshoot),
        label = "end",
    )
    Row(
        modifier = Modifier
            .height(TabHeight)
            .clip(CircleShape)
            .background(capsule)
            .tiopSelectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = tab.label }
            .padding(start = TabStart, end = end),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabGlyph(icon = tab.icon, filled = selected, ink = ink, capsule = capsuleColor)
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally(motion.tween(OPEN_MILLIS, TiopMotion.Overshoot)) +
                fadeIn(motion.tween(COLOR_MILLIS)),
            exit = shrinkHorizontally(motion.tween(OPEN_MILLIS, TiopMotion.Overshoot)) +
                fadeOut(motion.tween(COLOR_MILLIS)),
        ) {
            Text(
                text = tab.label,
                style = TiopTheme.type.tabSelected,
                color = ink,
                maxLines = 1,
                // TalkBack reads the label once, from the tab itself.
                modifier = Modifier.padding(start = LabelGap).clearAndSetSemantics {},
            )
        }
    }
}

/**
 * Draws the [icon] in [ink]: its shape outlined, or filled when [filled] with its details in the [capsule] colour so
 * that they show through the fill.
 */
@Composable
private fun TabGlyph(icon: TabIcon, filled: Boolean, ink: Color, capsule: Color) {
    val shape = remember(icon) { PathParser().parsePathString(icon.shape).toPath() }
    val line = remember(icon) { PathParser().parsePathString(icon.line).toPath() }
    Canvas(modifier = Modifier.size(IconSize)) {
        scale(scale = size.width / ICON_GRID, pivot = Offset.Zero) {
            val stroke = Stroke(width = ICON_STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (filled) drawPath(path = shape, color = ink)
            drawPath(path = shape, color = ink, style = stroke)
            drawPath(path = line, color = if (filled) capsule else ink, style = stroke)
        }
    }
}

@Preview
@Composable
private fun TiopBottomBarPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(modifier = Modifier.height(120.dp), background = { TiopBackdrop() }) {
            Box(Modifier.fillMaxSize()) {
                TiopBottomBar(
                    tabs = listOf(
                        BottomBarTab(icon = TabIcons.Today, label = "Aujourd'hui"),
                        BottomBarTab(icon = TabIcons.Recipes, label = "Recettes"),
                        BottomBarTab(icon = TabIcons.Places, label = "Carte"),
                        BottomBarTab(icon = TabIcons.History, label = "Historique"),
                    ),
                    selectedTab = 0,
                    onTabSelected = {},
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = TiopSpacing.space2),
                )
            }
        }
    }
}
