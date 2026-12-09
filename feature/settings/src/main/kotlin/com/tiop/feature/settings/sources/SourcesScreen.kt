package com.tiop.feature.settings.sources

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tiop.core.design.catalog.TiopStyles
import com.tiop.core.design.component.SelectOption
import com.tiop.core.design.component.TiopBackdrop
import com.tiop.core.design.component.TiopBottomSheet
import com.tiop.core.design.component.TiopCard
import com.tiop.core.design.component.TiopEntrySheet
import com.tiop.core.design.component.TiopListRow
import com.tiop.core.design.component.TiopSecondaryButton
import com.tiop.core.design.component.TiopSection
import com.tiop.core.design.component.TiopSelectOption
import com.tiop.core.design.component.TiopTopBar
import com.tiop.core.design.theme.TiopSpacing
import com.tiop.core.design.theme.TiopTheme
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.youtube.ChannelRole
import com.tiop.core.engine.youtube.YouTubeChannel
import com.tiop.feature.settings.R
import io.github.krawist.design.glass.GlassScreen
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** « Sources de recettes » with its view model; [onBack] leaves it. */
@Composable
internal fun SourcesRoute(onBack: () -> Unit, viewModel: SourcesViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SourcesScreen(
        uiState = uiState,
        actions = SourcesActions(
            onBack = onBack,
            addChannel = viewModel::addChannel,
            onRoleSelected = viewModel::onRoleSelected,
            onRemove = viewModel::onRemove,
            onSourceToggled = viewModel::onSourceToggled,
        ),
    )
}

/**
 * « Sources de recettes »: the YouTube channels followed with their role and their new recipes, « Ajouter une
 * chaîne », then the other sources, each turned on or off by a touch, and the day of the last check.
 */
@Composable
internal fun SourcesScreen(uiState: SourcesUiState?, actions: SourcesActions, modifier: Modifier = Modifier) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var openChannelId by rememberSaveable { mutableStateOf<String?>(null) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(TiopSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(TiopSpacing.space5),
    ) {
        TiopTopBar(
            title = stringResource(R.string.sources_title),
            backLabel = stringResource(R.string.settings_back),
            onBack = actions.onBack,
        )
        Text(
            text = stringResource(R.string.sources_intro),
            style = TiopTheme.type.bodySmall,
            color = TiopTheme.inkMuted,
        )
        uiState?.let { state ->
            ChannelsSection(state = state, onOpen = { openChannelId = it }, onAdd = { adding = true })
            OtherSources(state = state, onToggle = actions.onSourceToggled)
            Text(
                text = lastCheckText(state.lastCheck),
                style = TiopTheme.type.caption,
                color = TiopTheme.inkMuted,
            )
        }
    }
    if (adding) {
        val notFound = stringResource(R.string.sources_not_found)
        TiopEntrySheet(
            title = stringResource(R.string.sources_add_title),
            initial = "",
            onSave = { text -> notFound.takeUnless { actions.addChannel(text) } },
            onDismiss = { adding = false },
        )
    }
    uiState?.channels?.firstOrNull { it.channel.id == openChannelId }?.let { row ->
        ChannelSheet(channel = row.channel, actions = actions, onDismiss = { openChannelId = null })
    }
}

/** Draws « Chaînes YouTube »: each channel, which [onOpen] opens, then « Ajouter une chaîne » with [onAdd]. */
@Composable
private fun ChannelsSection(state: SourcesUiState, onOpen: (String) -> Unit, onAdd: () -> Unit) {
    TiopSection(title = stringResource(R.string.sources_channels)) {
        if (state.channels.isNotEmpty()) {
            TiopCard {
                state.channels.forEachIndexed { index, row ->
                    TiopListRow(
                        label = row.channel.name,
                        subtitle = channelSubtitle(row),
                        last = index == state.channels.lastIndex,
                        onClick = { onOpen(row.channel.id) },
                    )
                }
            }
        }
        TiopSecondaryButton(text = stringResource(R.string.sources_add), onClick = onAdd)
    }
}

/** Draws « Autres sources »: the YouTube channels together, TheMealDB and the Wikibooks Cookbook, each a switch. */
@Composable
private fun OtherSources(state: SourcesUiState, onToggle: (SourceSwitch, Boolean) -> Unit) {
    TiopSection(title = stringResource(R.string.sources_others)) {
        TiopCard {
            listOf(
                Triple(SourceSwitch.YouTube, R.string.sources_youtube, R.string.sources_youtube_subtitle) to
                    state.youTube,
                Triple(SourceSwitch.TheMealDb, R.string.sources_themealdb, R.string.sources_themealdb_subtitle) to
                    state.theMealDb,
                Triple(SourceSwitch.Wikibooks, R.string.sources_wikibooks, R.string.sources_wikibooks_subtitle) to
                    state.wikibooks,
            ).forEachIndexed { index, (source, on) ->
                TiopListRow(
                    label = stringResource(source.second),
                    subtitle = stringResource(source.third),
                    value = stringResource(if (on) R.string.sources_on else R.string.sources_off),
                    valueColor = TiopTheme.palette.greenInk.takeIf { on },
                    last = index == 2,
                    onClick = { onToggle(source.first, !on) },
                )
            }
        }
    }
}

/** Draws the sheet of the [channel]: its role to choose, then « Retirer la chaîne »; [onDismiss] closes it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChannelSheet(channel: YouTubeChannel, actions: SourcesActions, onDismiss: () -> Unit) {
    TiopBottomSheet(title = channel.name, onDismiss = onDismiss) {
        ChannelRole.entries.forEach { role ->
            TiopSelectOption(
                option = SelectOption(value = role, title = roleName(role)),
                selected = role == channel.role,
                onClick = {
                    actions.onRoleSelected(channel.id, role)
                    onDismiss()
                },
            )
        }
        TiopSecondaryButton(
            text = stringResource(R.string.sources_remove),
            onClick = {
                actions.onRemove(channel.id)
                onDismiss()
            },
        )
    }
}

/** Returns what Tiop takes from a channel of [role], as the user reads it. */
@Composable
private fun roleName(role: ChannelRole): String = stringResource(
    when (role) {
        ChannelRole.Meals -> R.string.sources_role_meals
        ChannelRole.Desserts -> R.string.sources_role_desserts
        ChannelRole.Places -> R.string.sources_role_places
    },
)

/**
 * Returns the line under a channel: its role, and its new recipes when it gave some, such as « Repas · 3 nouvelles
 * vidéos ».
 */
@Composable
private fun channelSubtitle(row: ChannelRow): String {
    val role = roleName(row.channel.role)
    return if (row.newRecipes > 0) {
        stringResource(
            R.string.sources_role_new,
            role,
            pluralStringResource(R.plurals.sources_new_videos, row.newRecipes, row.newRecipes),
        )
    } else {
        role
    }
}

/** Returns « Dernière vérification : dimanche 6 décembre », or that the sources were never checked. */
@Composable
private fun lastCheckText(day: LocalDate?): String = day?.let {
    stringResource(
        R.string.sources_last_check,
        it.format(DateTimeFormatter.ofPattern("EEEE d MMMM", LocalConfiguration.current.locales[0])),
    )
} ?: stringResource(R.string.sources_never_checked)

@Preview(heightDp = 900)
@Composable
private fun SourcesScreenPreview(@PreviewParameter(TiopStyles::class) style: TiopStyle) {
    TiopTheme(style = style) {
        GlassScreen(background = { TiopBackdrop() }) {
            SourcesScreen(
                uiState = SourcesUiState(
                    channels = listOf(
                        ChannelRow(
                            channel = YouTubeChannel(
                                id = "1",
                                name = "Cooking With Claudy",
                                role = ChannelRole.Meals,
                                isDefault = true,
                                removed = false,
                            ),
                            newRecipes = 3,
                        ),
                        ChannelRow(
                            channel = YouTubeChannel(
                                id = "2",
                                name = "Melo Aleau",
                                role = ChannelRole.Places,
                                isDefault = true,
                                removed = false,
                            ),
                            newRecipes = 0,
                        ),
                    ),
                    youTube = true,
                    theMealDb = true,
                    wikibooks = false,
                    lastCheck = LocalDate.parse("2026-12-06"),
                ),
                actions = SourcesActions(
                    onBack = {},
                    addChannel = { true },
                    onRoleSelected = { _, _ -> },
                    onRemove = {},
                    onSourceToggled = { _, _ -> },
                ),
            )
        }
    }
}
