package com.tiop.core.data.discover

import com.tiop.core.engine.source.RecipeSource

/** The sources the phone searches beyond its catalogue. */
interface DiscoverySources {
    /** Returns the sources the user did not turn off, TheMealDB first, quick, then the Wikibooks Cookbook. */
    suspend fun active(): List<RecipeSource>
}
