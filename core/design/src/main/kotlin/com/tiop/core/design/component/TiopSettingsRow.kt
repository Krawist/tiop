package com.tiop.core.design.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val RowMinHeight = 52.dp
private val SubtitleGap = 2.dp
private val DotSize = 7.dp
private val DotGap = 6.dp
private val ChevronSize = 16.dp

/**
 * One row of Réglages and of the pages it opens, in a [TiopCard]: a coloured tile with its [icon], the [label], what
 * the row is set to, and a chevron when it opens something. A divider separates it from the next row unless it is
 * the [last] one.
 *
 * @param tileColor The colour of the tile, such as red for health or amber for the meals.
 * @param subtitle A line under the [label] that says what the row does; `null` for none.
 * @param value What the row is set to, such as « 72 kg » or « Connecté »; `null` for none.
 * @param valueTone How the [value] reads: plain, a state that works, or something to do.
 * @param onClick What a touch on the row does; `null` when it cannot be touched.
 * @param trailing A control drawn in place of the [value] and the chevron, such as a choice of two styles; `null` for
 *   none.
 */
@Composable
fun TiopSettingsRow(
    label: String,
    @DrawableRes icon: Int,
    tileColor: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    valueTone: SettingsValueTone = SettingsValueTone.Plain,
    last: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val type = TiopTheme.type
    Column(modifier = modifier.fillMaxWidth()) {
        val touch = onClick?.let { Modifier.tiopClickable(role = Role.Button, onClick = it) } ?: Modifier
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RowMinHeight)
                .then(touch)
                .padding(horizontal = CardPadding, vertical = TiopSpacing.space2),
            horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TiopIconTile(icon = icon, color = tileColor)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SubtitleGap)) {
                Text(text = label, style = type.row, color = TiopTheme.palette.ink)
                subtitle?.let { Text(text = it, style = type.caption, color = TiopTheme.inkMuted) }
            }
            if (trailing == null) {
                value?.let { SettingsValue(text = it, tone = valueTone) }
                if (onClick != null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron),
                        contentDescription = null,
                        tint = TiopTheme.palette.inkFaint,
                        modifier = Modifier.size(ChevronSize),
                    )
                }
            } else {
                trailing()
            }
        }
        if (!last) CardDivider()
    }
}

/** Draws [text] on the right of a row in the colour of its [tone], after a green dot for a state that works. */
@Composable
private fun SettingsValue(text: String, tone: SettingsValueTone) {
    val palette = TiopTheme.palette
    Row(horizontalArrangement = Arrangement.spacedBy(DotGap), verticalAlignment = Alignment.CenterVertically) {
        if (tone == SettingsValueTone.Status) {
            Box(modifier = Modifier.size(DotSize).background(palette.green, CircleShape))
        }
        Text(
            text = text,
            style = TiopTheme.type.bodySmall,
            color = when (tone) {
                SettingsValueTone.Plain -> TiopTheme.inkMuted
                SettingsValueTone.Status -> palette.greenInk
                SettingsValueTone.Action -> palette.greenStrong
            },
            textAlign = TextAlign.End,
        )
    }
}

@Preview
@Composable
private fun TiopSettingsRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            val palette = TiopTheme.palette
            TiopCard(modifier = Modifier.padding(TiopSpacing.space4)) {
                TiopSettingsRow(
                    label = "Santé et nutrition",
                    icon = R.drawable.ic_heart,
                    tileColor = palette.red,
                    value = "72 kg · Maintien",
                    onClick = {},
                )
                TiopSettingsRow(
                    label = "Cauri",
                    icon = R.drawable.ic_cauri,
                    tileColor = palette.amber,
                    value = "Connecté",
                    valueTone = SettingsValueTone.Status,
                    onClick = {},
                )
                TiopSettingsRow(
                    label = "Gemini",
                    icon = R.drawable.ic_play,
                    tileColor = palette.red,
                    value = "Ajouter une clé",
                    valueTone = SettingsValueTone.Action,
                    last = true,
                    onClick = {},
                )
            }
        }
    }
}
