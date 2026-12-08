package com.tiop.core.data.discover

/** Reaches beyond the catalogue: the recipes of the sources, searched and discovered from the phone. */
interface RecipeDiscovery {
    /** Searches the sources for [text], and keeps the recipes found aside. */
    suspend fun search(text: String): DiscoveryResult

    /** Fetches one random recipe of the sources, and keeps it aside. */
    suspend fun discover(): DiscoveryResult

    /** Fetches [count] random recipes, for « Nouveautés »; the sources unreachable, nothing changes. */
    suspend fun refresh(count: Int)
}
