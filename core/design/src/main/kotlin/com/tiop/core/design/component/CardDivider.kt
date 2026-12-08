package com.tiop.core.design.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle

private val DividerWidth = 1.dp

// On glass, the divider is ink at 8 % so that the backdrop shows through it.
private const val GLASS_DIVIDER_ALPHA = 0.08f

/** Draws the line between two rows of a [TiopCard], aligned with their text. */
@Composable
internal fun CardDivider() {
    val palette = TiopTheme.palette
    val color = if (TiopTheme.style == TiopStyle.Glass) palette.ink.copy(alpha = GLASS_DIVIDER_ALPHA) else palette.line
    HorizontalDivider(modifier = Modifier.padding(horizontal = CardPadding), thickness = DividerWidth, color = color)
}
