package com.tiop.tools.catalogue

import com.tiop.core.engine.source.RecipeSource

/** Builds the base catalogue from the recipe sources. */
internal interface CatalogueBuilder {
    /**
     * Crawls the [sources], normalizes each recipe with the [inputs], merges the duplicates, and creates the
     * [BuildResult] of [version]. The [skippedPages] are the pages the sources reported while crawling.
     */
    suspend fun build(
        version: Int,
        sources: Collection<RecipeSource>,
        inputs: BuildInputs,
        skippedPages: () -> List<String>,
    ): BuildResult
}
