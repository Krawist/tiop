package com.tiop.core.data.discover

import com.tiop.core.engine.source.RecipeSource

/**
 * The sources the phone searches beyond its catalogue.
 *
 * @property all TheMealDB first, quick, then the Wikibooks Cookbook.
 */
class DiscoverySources(val all: List<RecipeSource>)
