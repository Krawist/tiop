package com.tiop.feature.settings.sources

import java.time.LocalDate

/**
 * What « Sources de recettes » shows.
 *
 * @property channels The YouTube channels followed, by name.
 * @property youTube Whether the YouTube channels are read.
 * @property theMealDb Whether TheMealDB is read.
 * @property wikibooks Whether the Wikibooks Cookbook is read.
 * @property lastCheck The day the sources were last checked; `null` before the first check.
 */
internal data class SourcesUiState(
    val channels: List<ChannelRow>,
    val youTube: Boolean,
    val theMealDb: Boolean,
    val wikibooks: Boolean,
    val lastCheck: LocalDate?,
)
