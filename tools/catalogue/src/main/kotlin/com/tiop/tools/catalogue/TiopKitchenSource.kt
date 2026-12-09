package com.tiop.tools.catalogue

import com.tiop.core.engine.source.RawIngredient
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.source.RecipeSource
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.serialization.json.Json

private const val TIOP_SOURCE = "tiop"

/**
 * [RecipeSource] of the Cameroonian recipes written for Tiop, read from the [file]. They have no page of their own:
 * their URL is empty, and Tiop is their attribution.
 */
internal class TiopKitchenSource(private val file: File) : RecipeSource {
    override val id: String = TIOP_SOURCE

    // Read once, when first needed.
    private val recipes by lazy { Json.decodeFromString<List<TiopRecipe>>(file.readText()).map(::rawOf) }

    override fun crawl(): Flow<RawRecipe> = recipes.asFlow()

    override suspend fun search(text: String): List<RawRecipe> =
        recipes.filter { it.name.contains(other = text.trim(), ignoreCase = true) }

    override suspend fun fetch(externalId: String): RawRecipe? = recipes.find { it.externalId == externalId }

    override suspend fun random(): RawRecipe? = recipes.randomOrNull()
}

/** Reads one [recipe] written for Tiop and creates its [RawRecipe], a dish of Cameroon. */
private fun rawOf(recipe: TiopRecipe) = RawRecipe(
    source = TIOP_SOURCE,
    externalId = recipe.id,
    url = "",
    name = recipe.name,
    servings = recipe.servings,
    totalMinutes = recipe.minutes,
    ingredients = recipe.ingredients.map { RawIngredient(text = it, name = null, measure = null) },
    steps = recipe.steps,
    area = "Cameroonian",
    category = recipe.category,
    tags = emptySet(),
    photoUrl = null,
    videoUrl = null,
    licence = null,
    attribution = "Tiop",
    revision = null,
    // The recipes written for Tiop are in French, its first language.
    language = "fr",
)
