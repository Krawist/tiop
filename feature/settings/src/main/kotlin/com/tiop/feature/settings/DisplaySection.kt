package com.tiop.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopInlineSegmentedControl
import com.tiop.core.design.component.TiopSettingsRow
import com.tiop.core.design.component.TiopSettingsSection
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle

/**
 * Draws « Affichage », where the display [style] is chosen on its row and saved at once with [onStyleSelected], then
 * « Rappels », whose row [onOpenReminders] opens.
 */
@Composable
internal fun DisplaySection(style: TiopStyle, onStyleSelected: (TiopStyle) -> Unit, onOpenReminders: () -> Unit) {
    val palette = TiopTheme.palette
    TiopSettingsSection(title = stringResource(R.string.settings_display)) {
        TiopCard {
            TiopSettingsRow(
                label = stringResource(R.string.settings_style),
                icon = DesignR.drawable.ic_palette,
                tileColor = palette.blue,
                last = true,
                trailing = {
                    TiopInlineSegmentedControl(
                        options = TiopStyle.entries.map { styleName(it) },
                        selected = style.ordinal,
                        onSelect = { onStyleSelected(TiopStyle.entries[it]) },
                    )
                },
            )
        }
    }
    TiopSettingsSection(title = stringResource(R.string.settings_reminders)) {
        TiopCard {
            TiopSettingsRow(
                label = stringResource(R.string.settings_reminders_times),
                icon = DesignR.drawable.ic_bell,
                tileColor = palette.amber,
                last = true,
                onClick = onOpenReminders,
            )
        }
    }
}

/** Returns the name the user reads for [style]. */
@Composable
private fun styleName(style: TiopStyle): String = stringResource(
    when (style) {
        TiopStyle.Classic -> R.string.settings_style_classic
        TiopStyle.Glass -> R.string.settings_style_glass
    },
)
