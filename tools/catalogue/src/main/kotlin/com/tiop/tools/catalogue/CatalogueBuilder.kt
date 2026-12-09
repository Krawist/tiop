package com.tiop.tools.catalogue

import com.tiop.core.engine.source.RecipeSource

/** Builds the base catalogue from the recipe sources. */
internal interface CatalogueBuilder {
    /**
     * Crawls the [sources], normalizes each recipe with the [inputs], merges the duplicates, finds a photo for the
     * recipes without one, and creates the [BuildResult] of [version]; a recipe still without a photo is left out. The
     * [skippedPages] are the pages the sources reported while crawling.
     */
    suspend fun build(
        version: Int,
        sources: Collection<RecipeSource>,
        inputs: BuildInputs,
        skippedPages: () -> List<String>,
    ): BuildResult
}
