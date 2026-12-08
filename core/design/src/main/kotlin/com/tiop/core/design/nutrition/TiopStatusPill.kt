package com.tiop.core.design.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val PillHeight = 24.dp
private val LargePillHeight = 28.dp
private val IconSize = 13.dp
private val IconGap = 3.dp
private val StartPadding = 6.dp
private val EndPadding = 8.dp

/**
 * The [status] of a nutritional figure: its icon and its word on its soft colour. The colour is never alone: the icon
 * always goes with it.
 *
 * @param large Whether it is the larger pill of a nutrient's sheet.
 */
@Composable
fun TiopStatusPill(status: NutrientStatus, modifier: Modifier = Modifier, large: Boolean = false) {
    val colors = TiopTheme.statusColors(status)
    Row(
        modifier = modifier
            .height(if (large) LargePillHeight else PillHeight)
            .background(colors.background, CircleShape)
            .padding(start = StartPadding, end = EndPadding),
        horizontalArrangement = Arrangement.spacedBy(IconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(statusIcon(status)),
            contentDescription = null,
            tint = colors.text,
            modifier = Modifier.size(IconSize),
        )
        Text(
            text = statusWord(status),
            style = if (large) TiopTheme.type.label else TiopTheme.type.pill,
            color = colors.text,
            maxLines = 1,
        )
    }
}

@Preview
@Composable
private fun TiopStatusPillPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            Row(
                modifier = Modifier.padding(TiopSpacing.space4),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
            ) {
                NutrientStatus.entries.forEach { TiopStatusPill(status = it) }
            }
        }
    }
}
