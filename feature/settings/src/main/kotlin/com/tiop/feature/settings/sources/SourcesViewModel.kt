package com.tiop.feature.settings.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.youtube.ChannelRepository
import com.tiop.core.data.youtube.SourceSettings
import com.tiop.core.data.youtube.YouTubeDiscovery
import com.tiop.core.engine.youtube.ChannelRole
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Duration
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val THEMEALDB = "themealdb"
private const val WIKIBOOKS = "wikibooks"

// « 3 nouvelles vidéos »: the recipes a channel gave in the last week.
private val NewWindow = Duration.ofDays(7)

/** « Sources de recettes »: the YouTube channels followed, the other sources and their switches. */
@HiltViewModel
internal class SourcesViewModel @Inject constructor(
    private val channels: ChannelRepository,
    private val settings: SourceSettings,
    private val youTube: YouTubeDiscovery,
    clock: Clock,
) : ViewModel() {
    private val switches = combine(
        settings.isOn(SourceSettings.YOUTUBE),
        settings.isOn(THEMEALDB),
        settings.isOn(WIKIBOOKS),
        ::Triple,
    )

    val uiState: StateFlow<SourcesUiState?> = combine(
        channels.channels,
        channels.recipesSince(clock.instant().minus(NewWindow)),
        switches,
        settings.lastCheck,
    ) { followed, counts, (videos, theMealDb, wikibooks), checked ->
        SourcesUiState(
            channels = followed.map { ChannelRow(channel = it, newRecipes = counts[it.id] ?: 0) },
            youTube = videos,
            theMealDb = theMealDb,
            wikibooks = wikibooks,
            lastCheck = checked?.atZone(ZoneId.systemDefault())?.toLocalDate(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    init {
        // The channels Tiop starts with show before its first check.
        viewModelScope.launch { youTube.addDefaultChannels() }
    }

    /** Follows the channel of the link or handle [text]; returns whether one was found. */
    suspend fun addChannel(text: String): Boolean = youTube.addChannel(text) != null

    /** Gives the channel [channelId] the [role]. */
    fun onRoleSelected(channelId: String, role: ChannelRole) {
        viewModelScope.launch {
            channels.channels.first().firstOrNull { it.id == channelId }?.let { channels.save(it.copy(role = role)) }
        }
    }

    /** Stops following the channel [channelId]. */
    fun onRemove(channelId: String) {
        viewModelScope.launch { channels.remove(channelId) }
    }

    /** Turns the source [source] on or off, [on]. */
    fun onSourceToggled(source: SourceSwitch, on: Boolean) {
        viewModelScope.launch {
            settings.setOn(
                source = when (source) {
                    SourceSwitch.YouTube -> SourceSettings.YOUTUBE
                    SourceSwitch.TheMealDb -> THEMEALDB
                    SourceSwitch.Wikibooks -> WIKIBOOKS
                },
                on = on,
            )
        }
    }
}
