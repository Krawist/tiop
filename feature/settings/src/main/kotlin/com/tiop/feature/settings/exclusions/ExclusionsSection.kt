package com.tiop.feature.settings.exclusions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.tiop.core.design.component.TiopAddChip
import com.tiop.core.design.component.TiopBanChip
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopSettingsSection
import com.tiop.core.design.interaction.tiopClickable
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import com.tiop.feature.settings.R

/**
 * Draws « Jamais dans mes plats »: a red chip per food kept out, « Ajouter », and what it means. A touch on the card
 * calls [onOpen], which opens the page of the [exclusions].
 */
@Composable
internal fun ExclusionsSection(exclusions: List<Exclusion>, onOpen: () -> Unit) {
    TiopSettingsSection(title = stringResource(R.string.settings_exclusions)) {
        TiopCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .tiopClickable(role = Role.Button, onClick = onOpen)
                    .padding(TiopSpacing.space4),
                verticalArrangement = Arrangement.spacedBy(TiopSpacing.space3),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                    verticalArrangement = Arrangement.spacedBy(TiopSpacing.space2),
                ) {
                    exclusionNames(exclusions).forEach { TiopBanChip(text = it) }
                    TiopAddChip(text = stringResource(R.string.settings_exclusions_add), onClick = onOpen)
                }
                Text(
                    text = stringResource(R.string.settings_exclusions_note),
                    style = TiopTheme.type.caption,
                    color = TiopTheme.inkMuted,
                )
            }
        }
    }
}

/** Returns the foods kept out once each, such as « Piment » and « Oignon cru », in the order of [exclusions]. */
@Composable
private fun exclusionNames(exclusions: List<Exclusion>): List<String> =
    exclusions.distinctBy { it.group to it.preparation }.map {
        if (it.preparation == Preparation.Raw) stringResource(R.string.exclusions_raw_name, it.group) else it.group
    }
