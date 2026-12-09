package com.tiop.feature.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.tiop.core.data.cauri.CauriStatus
import com.tiop.core.data.cauri.CauriSyncSchedule
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.theme.TiopTheme

/**
 * Draws « Liens »: where the link with Cauri stands, a row that turns it on or off with [onCauriLinked] when Cauri lets
 * Tiop in, then whether the meals are sent to Samsung Health, a row that opens « Santé et nutrition ».
 */
@Composable
internal fun LinksSection(uiState: SettingsUiState, onCauriLinked: (Boolean) -> Unit, onOpenHealth: () -> Unit) {
    val context = LocalContext.current
    TiopSection(title = stringResource(R.string.settings_links)) {
        TiopCard {
            uiState.cauri?.let { status ->
                TiopListRow(
                    label = stringResource(R.string.settings_cauri),
                    value = stringResource(cauriStatusText(status)),
                    valueColor = TiopTheme.palette.greenInk.takeIf { status == CauriStatus.Connected },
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
            TiopListRow(
                label = stringResource(R.string.settings_samsung_health),
                value = uiState.profile?.let {
                    val state = if (it.sendToHealthConnect) {
                        R.string.settings_samsung_health_on
                    } else {
                        R.string.settings_samsung_health_off
                    }
                    stringResource(state)
                },
                last = true,
                onClick = onOpenHealth,
            )
        }
    }
}

/** Returns the text of the row « Cauri » for the [status] of the link. */
@StringRes
private fun cauriStatusText(status: CauriStatus): Int = when (status) {
    CauriStatus.Connected -> R.string.settings_cauri_connected
    CauriStatus.Off -> R.string.settings_cauri_off
    CauriStatus.NotInstalled -> R.string.settings_cauri_not_installed
    CauriStatus.NotAllowed -> R.string.settings_cauri_not_allowed
}
