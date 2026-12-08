package com.tiop.core.data.discover

import com.tiop.core.engine.source.RawRecipe

/** Reaches beyond the catalogue: the recipes of the sources, searched and discovered from the phone. */
interface RecipeDiscovery {
    /** Searches the sources for [text], and keeps the recipes found aside. */
    suspend fun search(text: String): DiscoveryResult

    /** Fetches one random recipe of the sources, and keeps it aside. */
    suspend fun discover(): DiscoveryResult

    /** Normalizes the [recipe] read elsewhere, such as from a video, and keeps it aside. Returns its dish. */
    suspend fun setAside(recipe: RawRecipe): String

    /** Fetches [count] random recipes, for « Nouveautés »; the sources unreachable, nothing changes. */
    suspend fun refresh(count: Int)
}
