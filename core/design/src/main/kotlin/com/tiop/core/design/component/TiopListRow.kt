package com.tiop.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val RowMinHeight = 48.dp
private val LeadingWidth = 48.dp
private val SubtitleGap = 2.dp

/**
 * One row of a [TiopCard]: its [label] on the left and its [value] on the right, separated from the next row by a
 * divider unless it is the [last] one.
 *
 * @param leading A short text in a narrow column before the [label], such as the day « Dim. 6 » of a meal; `null` for
 *   none. An empty text keeps the column, so the labels of a list stay aligned.
 * @param subtitle A line under the [label] that says what the row is for; `null` for none.
 * @param value What the row is set to, such as « Classique »; `null` for none.
 * @param valueColor The colour of the [value] when it tells a state, such as red for an alert; `null` for the
 *   muted ink of a plain value.
 * @param onClick What a touch on the row does; `null` when it cannot be touched.
 */
@Composable
fun TiopListRow(
    label: String,
    modifier: Modifier = Modifier,
    leading: String? = null,
    subtitle: String? = null,
    value: String? = null,
    valueColor: Color? = null,
    last: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val palette = TiopTheme.palette
    val type = TiopTheme.type
    Column(modifier = modifier.fillMaxWidth()) {
        val touch = onClick?.let { Modifier.tiopClickable(role = Role.Button, onClick = it) } ?: Modifier
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RowMinHeight)
                .then(touch)
                .padding(horizontal = CardPadding, vertical = TiopSpacing.space3),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.let {
                Text(
                    text = it,
                    style = type.subtitle,
                    color = TiopTheme.inkMuted,
                    modifier = Modifier.width(LeadingWidth),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SubtitleGap)) {
                Text(text = label, style = type.row, color = palette.ink)
                subtitle?.let { Text(text = it, style = type.subtitle, color = TiopTheme.inkMuted) }
            }
            value?.let {
                Text(
                    text = it,
                    style = if (valueColor ==
                        null
                    ) {
                        type.bodySmall
                    } else {
                        type.label.copy(fontSize = type.bodySmall.fontSize)
                    },
                    color = valueColor ?: TiopTheme.inkMuted,
                    textAlign = TextAlign.End,
                )
            }
        }
        if (!last) CardDivider()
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
