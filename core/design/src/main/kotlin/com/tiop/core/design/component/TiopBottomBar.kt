package com.tiop.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen
import io.github.krawist.design.glass.GlassSurface

private val BarHeight = 64.dp
private val BarPadding = 6.dp
private val TabGap = 4.dp
private val IconSize = 22.dp
private val LabelGap = 2.dp
private val BarElevation = 12.dp
private val SelectedElevation = 2.dp

// Selected tab of the Classic style: a terracotta capsule at 14 %.
private const val CLASSIC_SELECTED_ALPHA = 0.14f

/**
 * Floating pill at the bottom of the tabs, 16 dp from the sides and 24 dp from the bottom. The selected tab is a
 * tinted capsule. It is a glass surface in the Glass style and an opaque white pill with a soft shadow in the Classic
 * style, the one elevated surface of that style.
 *
 * @param selectedTab Index of the selected tab in [tabs].
 */
@Composable
fun TiopBottomBar(
    tabs: List<BottomBarTab>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        shape = CircleShape,
        strong = true,
        elevation = BarElevation,
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = TiopSpacing.space4, end = TiopSpacing.space4, bottom = TiopSpacing.space6)
            .fillMaxWidth()
            .height(BarHeight),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(BarPadding).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(TabGap),
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    tab = tab,
                    selected = index == selectedTab,
                    onClick = { onTabSelected(index) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    }
}

/** Draws one [tab], its icon above its label, in a capsule when [selected]. */
@Composable
private fun Tab(tab: BottomBarTab, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    val capsule = when {
        !selected -> Modifier
        TiopTheme.style == TiopStyle.Glass ->
            Modifier
                .shadow(elevation = SelectedElevation, shape = CircleShape, spotColor = palette.shadow)
                .background(palette.glassSelected, CircleShape)
        else -> Modifier.background(palette.terracotta.copy(alpha = CLASSIC_SELECTED_ALPHA), CircleShape)
    }
    val color = if (selected) palette.terracottaStrong else palette.tabInk
    Column(
        modifier = modifier
            .then(capsule)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LabelGap, Alignment.CenterVertically),
    ) {
        Icon(
            painter = painterResource(tab.icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(IconSize),
        )
        Text(text = tab.label, style = if (selected) type.tabSelected else type.tab, color = color)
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
                        BottomBarTab(icon = R.drawable.ic_tab_today, label = "Aujourd'hui"),
                        BottomBarTab(icon = R.drawable.ic_tab_recipes, label = "Recettes"),
                        BottomBarTab(icon = R.drawable.ic_tab_places, label = "Carte"),
                        BottomBarTab(icon = R.drawable.ic_tab_history, label = "Historique"),
                    ),
                    selectedTab = 0,
                    onTabSelected = {},
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
