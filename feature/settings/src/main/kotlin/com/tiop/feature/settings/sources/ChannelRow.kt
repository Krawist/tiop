package com.tiop.feature.settings.sources

import com.tiop.core.engine.youtube.YouTubeChannel

/**
 * A channel as « Sources de recettes » lists it.
 *
 * @property channel The channel.
 * @property newRecipes How many recipes it gave in the last week.
 */
internal data class ChannelRow(val channel: YouTubeChannel, val newRecipes: Int)
