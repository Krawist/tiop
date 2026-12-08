package com.tiop.tools.catalogue

import com.tiop.core.engine.merge.RecipeMerger
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.normalize.MatchMethod
import com.tiop.core.engine.normalize.NormalizedRecipe
import com.tiop.core.engine.normalize.RecipeNormalizer
import com.tiop.core.engine.source.RecipeSource
import com.tiop.core.sources.catalogue.Catalogue
import kotlinx.coroutines.flow.toList

// A match through part of a name, such as « onion » for « onion powder », is shown for review.
private const val SURE_CONFIDENCE = 0.8

private const val CAMEROONIAN = "Cameroonian"

/** Default implementation for [CatalogueBuilder]. */
internal class CatalogueBuilderImpl(
    private val normalizer: RecipeNormalizer,
    private val merger: RecipeMerger,
    private val log: (String) -> Unit,
) : CatalogueBuilder {
    override suspend fun build(
        version: Int,
        sources: Collection<RecipeSource>,
        inputs: BuildInputs,
        skippedPages: () -> List<String>,
    ): BuildResult {
        val byId = inputs.ingredients.associateBy { it.id }
        val normalized = sources.associate { source ->
            log("Crawling ${source.id}…")
            val recipes = source.crawl().toList()
                .map {
                    normalizer.normalize(raw = it, aliases = inputs.aliases, ingredients = byId, picks = inputs.picks)
                }
                // A source may list a recipe twice, such as a page in two categories.
                .distinctBy { it.recipe.dish.id }
            log("${source.id}: ${recipes.size} recipes")
            source.id to recipes
        }
        val all = normalized.values.flatten()
        val kept = all.filter { it.recipe.dish.area in inputs.areas && it.recipe.dish.id !in inputs.dropped }
        val merged = merger.merge(recipes = kept.map { it.recipe }, refused = inputs.refused)
        return BuildResult(
            catalogue = Catalogue(version = version, recipes = merged.recipes),
            report = BuildReport(
                recipesBySource = normalized.mapValues { it.value.size },
                skippedPages = skippedPages(),
                leftOut = all.size - kept.size,
                unmatched = kept.flatMap { it.lines }.filter { it.method == MatchMethod.None },
                lowConfidence = kept.flatMap { it.lines }
                    .filter { it.method != MatchMethod.None && it.confidence < SURE_CONFIDENCE },
                servingsAssumed = kept.filter(NormalizedRecipe::servingsAssumed).map { it.recipe.dish.id },
                merges = merged.merges,
                completeIds = merged.recipes.filter(::isComplete).map { it.dish.id }.toSet(),
                cameroonian = merged.recipes.filter { it.dish.area == CAMEROONIAN }.associate {
                    it.dish.id to
                        it.dish.name
                },
                total = merged.recipes.size,
            ),
        )
    }

    /** Returns whether every line of the [recipe] has an ingredient and grams, so its nutrition is complete. */
    private fun isComplete(recipe: Recipe): Boolean = recipe.ingredients.isNotEmpty() &&
        recipe.ingredients.all { it.gramsPerPortion == 0.0 || it.ingredientId != null && it.gramsPerPortion != null }
}
