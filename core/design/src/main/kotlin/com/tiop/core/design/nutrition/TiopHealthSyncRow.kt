package com.tiop.core.design.nutrition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.tiop.core.design.R
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.CardPadding
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopSwitch
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import io.github.krawist.design.glass.GlassScreen

private val RowMinHeight = 64.dp
private val TextGap = 2.dp
private val CheckSize = 16.dp

/**
 * « Envoyer mes repas » to Samsung Health, in a card with its switch, and under it, once a meal was sent, the line
 * « Envoyé à Samsung Health à HH:MM ».
 *
 * @param sentAt Time of the last successful send, already written as « 19:42 »; `null` when there is none to show.
 */
@Composable
fun TiopHealthSyncRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    sentAt: String? = null,
) {
    val type = TiopTheme.type
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2)) {
        TiopCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = RowMinHeight)
                    .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
                    .padding(horizontal = CardPadding),
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TextGap)) {
                    Text(
                        text = stringResource(R.string.health_sync_title),
                        style = type.row,
                        color = TiopTheme.palette.ink,
                    )
                    Text(
                        text = stringResource(R.string.health_sync_subtitle),
                        style = type.subtitle,
                        color = TiopTheme.inkMuted,
                    )
                }
                TiopSwitch(checked = checked)
            }
        }
        sentAt?.let {
            Row(
                horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_status_good),
                    contentDescription = null,
                    tint = TiopTheme.palette.green,
                    modifier = Modifier.size(CheckSize),
                )
                Text(
                    text = stringResource(R.string.health_sync_sent, it),
                    style = type.subtitle,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}

@Preview
@Composable
private fun TiopHealthSyncRowPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(fillMaxSize = false, background = { TiopBackdrop() }) {
            TiopHealthSyncRow(
                checked = true,
                onCheckedChange = {},
                sentAt = "19:42",
                modifier = Modifier.padding(TiopSpacing.space4),
            )
        }
    }
}
