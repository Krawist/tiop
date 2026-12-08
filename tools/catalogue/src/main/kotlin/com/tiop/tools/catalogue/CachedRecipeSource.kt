package com.tiop.tools.catalogue

import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.source.RecipeSource
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.serialization.json.Json

/**
 * A [RecipeSource] that saves what the [source] crawls into the [file], and crawls from that file instead when
 * [reuse] is set and the file exists: a new build then adjusts the matching without asking the sites again.
 */
internal class CachedRecipeSource(
    private val source: RecipeSource,
    private val file: File,
    private val reuse: Boolean,
) : RecipeSource by source {
    override fun crawl(): Flow<RawRecipe> = if (reuse && file.exists()) {
        Json.decodeFromString<List<RawRecipe>>(file.readText()).asFlow()
    } else {
        flow {
            val recipes = source.crawl().toList()
            file.parentFile.mkdirs()
            file.writeText(Json.encodeToString(recipes))
            recipes.forEach { emit(it) }
        }
    }
}
