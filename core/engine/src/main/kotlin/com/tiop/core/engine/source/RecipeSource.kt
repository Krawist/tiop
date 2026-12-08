package com.tiop.core.engine.source

import kotlinx.coroutines.flow.Flow

/**
 * A place recipes come from, such as TheMealDB or the Wikibooks Cookbook. Every source gives the same [RawRecipe], so
 * normalization treats them all alike.
 */
interface RecipeSource {
    /** Identifier of the source, kept in each recipe's origin, such as « themealdb ». */
    val id: String

    /** Reads every recipe of the source, one after another; a recipe that fails is skipped, never the whole crawl. */
    fun crawl(): Flow<RawRecipe>

    /** Returns the recipes of the source whose name matches [text]. */
    suspend fun search(text: String): List<RawRecipe>

    /** Returns the recipe [externalId], or `null` when the source has none. */
    suspend fun fetch(externalId: String): RawRecipe?

    /** Returns a recipe picked at random, for « Découvrir »; `null` when the source cannot give one. */
    suspend fun random(): RawRecipe?
}
