package com.tiop.core.design.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val RowMinHeight = 48.dp
private val DividerWidth = 1.dp

// On glass, the divider is ink at 8 % so that the backdrop shows through it.
private const val GLASS_DIVIDER_ALPHA = 0.08f

/**
 * One row of a [TiopCard]: its [label] on the left and its [value] on the right, separated from the next row by a
 * divider unless it is the [last] one.
 *
 * @param value What the row is set to, such as « Classique »; `null` for none.
 * @param onClick What a touch on the row does; `null` when it cannot be touched.
 */
@Composable
fun TiopListRow(
    label: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    last: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    Column(modifier = modifier.fillMaxWidth()) {
        val touch = onClick?.let { Modifier.clickable(role = Role.Button, onClick = it) } ?: Modifier
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(
                min = RowMinHeight,
            ).then(touch).padding(vertical = TiopSpacing.space3),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, style = type.row, color = palette.ink, modifier = Modifier.weight(1f))
            value?.let {
                Text(text = it, style = type.bodySmall, color = TiopTheme.inkMuted, textAlign = TextAlign.End)
            }
        }
        if (!last) {
            val divider = if (TiopTheme.style == TiopStyle.Glass) {
                palette.ink.copy(alpha = GLASS_DIVIDER_ALPHA)
            } else {
                palette.line
            }
            HorizontalDivider(thickness = DividerWidth, color = divider)
        }
    }
}

@Preview
@Composable
private fun TiopListRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopCard(modifier = Modifier.padding(TiopSpacing.space4)) {
                TiopListRow(label = "Prénom", value = "Krawist")
                TiopListRow(label = "Style d'affichage", value = "Classique", last = true, onClick = {})
            }
        }
    }
}
