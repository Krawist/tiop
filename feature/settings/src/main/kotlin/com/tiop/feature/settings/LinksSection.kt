package com.tiop.feature.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.tiop.core.data.cauri.CauriStatus
import com.tiop.core.data.cauri.CauriSyncSchedule
import com.tiop.core.design.R as DesignR
import com.tiop.core.design.component.SettingsValueTone
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopSettingsRow
import com.tiop.core.design.component.TiopSettingsSection
import com.tiop.core.design.theme.TiopTheme

/**
 * Draws « Liens »: where the link with Cauri stands, a row that turns it on or off with [onCauriLinked] when Cauri lets
 * Tiop in, whether the meals are sent to Samsung Health, a row that opens « Santé et nutrition », and the recipe
 * sources with the count of channels followed; [links] open the pages.
 */
@Composable
internal fun LinksSection(uiState: SettingsUiState, onCauriLinked: (Boolean) -> Unit, links: SettingsLinks) {
    val context = LocalContext.current
    val palette = TiopTheme.palette
    TiopSettingsSection(title = stringResource(R.string.settings_links)) {
        TiopCard {
            uiState.cauri?.let { status ->
                TiopSettingsRow(
                    label = stringResource(R.string.settings_cauri),
                    icon = DesignR.drawable.ic_cauri,
                    tileColor = palette.amber,
                    value = stringResource(cauriStatusText(status)),
                    valueTone = valueTone(working = status == CauriStatus.Connected),
                    onClick = when (status) {
                        CauriStatus.Connected -> {
                            { onCauriLinked(false) }
                        }
                        CauriStatus.Off -> {
                            {
                                onCauriLinked(true)
                                // The expenses of the last days come at once, not tomorrow.
                                CauriSyncSchedule.schedule(context)
                            }
                        }
                        CauriStatus.NotInstalled, CauriStatus.NotAllowed -> null
                    },
                )
            }
            val sending = uiState.profile?.sendToHealthConnect
            TiopSettingsRow(
                label = stringResource(R.string.settings_samsung_health),
                icon = DesignR.drawable.ic_heart,
                tileColor = palette.blue,
                value = sending?.let {
                    stringResource(
                        if (it) R.string.settings_samsung_health_on else R.string.settings_samsung_health_off,
                    )
                },
                valueTone = valueTone(working = sending == true),
                onClick = links.onOpenHealth,
            )
            TiopSettingsRow(
                label = stringResource(R.string.settings_sources),
                icon = DesignR.drawable.ic_book,
                tileColor = palette.green,
                value = uiState.channelCount?.let {
                    pluralStringResource(R.plurals.settings_sources_channels, it, it)
                },
                last = true,
                onClick = links.onOpenSources,
            )
        }
    }
}

/** Returns how a link reads: green with its dot when it is [working], plain otherwise. */
private fun valueTone(working: Boolean): SettingsValueTone =
    if (working) SettingsValueTone.Status else SettingsValueTone.Plain

/** Returns the text of the row « Cauri » for the [status] of the link. */
@StringRes
private fun cauriStatusText(status: CauriStatus): Int = when (status) {
    CauriStatus.Connected -> R.string.settings_cauri_connected
    CauriStatus.Off -> R.string.settings_cauri_off
    CauriStatus.NotInstalled -> R.string.settings_cauri_not_installed
    CauriStatus.NotAllowed -> R.string.settings_cauri_not_allowed
}
