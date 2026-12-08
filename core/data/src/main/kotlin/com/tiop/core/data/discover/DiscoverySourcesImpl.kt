package com.tiop.core.data.discover

import com.tiop.core.data.youtube.SourceSettings
import com.tiop.core.engine.source.RecipeSource
import kotlinx.coroutines.flow.first

/** Default implementation for [DiscoverySources]: [all] the sources, but those [settings] turned off. */
internal class DiscoverySourcesImpl(private val all: List<RecipeSource>, private val settings: SourceSettings) :
    DiscoverySources {
    override suspend fun active(): List<RecipeSource> = all.filter { settings.isOn(it.id).first() }
}
