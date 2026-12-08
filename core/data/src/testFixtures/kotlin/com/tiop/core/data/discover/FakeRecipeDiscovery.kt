package com.tiop.core.data.discover

import com.tiop.core.engine.source.RawRecipe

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

    /** The recipes set aside, in order; each gets the dish « dish-<its external ID> ». */
    val setAside = mutableListOf<RawRecipe>()

    override suspend fun setAside(recipe: RawRecipe): String {
        setAside += recipe
        return "dish-${recipe.externalId}"
    }

    override suspend fun refresh(count: Int) {
        refreshed += count
    }
}
