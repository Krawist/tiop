package com.tiop.core.data.discover

/** A [RecipeDiscovery] that gives [result] for every search and discovery, and keeps what it was asked. */
class FakeRecipeDiscovery : RecipeDiscovery {
    var result: DiscoveryResult = DiscoveryResult.Found(emptyList())
    val searched = mutableListOf<String>()
    var discoveries = 0
    var refreshed = 0

    override suspend fun search(text: String): DiscoveryResult {
        searched += text
        return result
    }

    override suspend fun discover(): DiscoveryResult {
        discoveries++
        return result
    }

    override suspend fun refresh(count: Int) {
        refreshed += count
    }
}
