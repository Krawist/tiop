package com.tiop.tools.catalogue

import com.tiop.core.engine.merge.RecipeMerger
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.model.RecipeText
import com.tiop.core.engine.normalize.MatchMethod
import com.tiop.core.engine.normalize.NormalizedRecipe
import com.tiop.core.engine.normalize.RecipeNormalizer
import com.tiop.core.engine.source.RecipeSource
import com.tiop.core.sources.catalogue.Catalogue
import com.tiop.core.sources.commons.PhotoFinder
import kotlinx.coroutines.flow.toList

// A match through part of a name, such as « onion » for « onion powder », is shown for review.
private const val SURE_CONFIDENCE = 0.8

private const val CAMEROONIAN = "Cameroonian"

/** Default implementation for [CatalogueBuilder]. */
internal class CatalogueBuilderImpl(
    private val normalizer: RecipeNormalizer,
    private val merger: RecipeMerger,
    private val photos: PhotoFinder,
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
        log("Searching the photos of ${merged.recipes.count { it.dish.photoUrl == null }} recipes…")
        val pictured = merged.recipes.map { withPhoto(recipe = it, inputs = inputs) }
        // A recipe without a photo spoils the lists: it waits in `no-photo-recipes.json` until one is found.
        val (pictures, hidden) = pictured.partition { it.dish.photoUrl != null }
        val shown = pictures.map { recipe -> recipe.withText(inputs.translations[recipe.dish.id]) }
        return BuildResult(
            catalogue = Catalogue(version = version, recipes = shown),
            report = BuildReport(
                recipesBySource = normalized.mapValues { it.value.size },
                skippedPages = skippedPages(),
                leftOut = all.size - kept.size,
                unmatched = kept.flatMap { it.lines }.filter { it.method == MatchMethod.None },
                lowConfidence = kept.flatMap { it.lines }
                    .filter { it.method != MatchMethod.None && it.confidence < SURE_CONFIDENCE },
                servingsAssumed = kept.filter(NormalizedRecipe::servingsAssumed).map { it.recipe.dish.id },
                merges = merged.merges,
                completeIds = shown.filter(::isComplete).map { it.dish.id }.toSet(),
                cameroonian = shown.filter { it.dish.area == CAMEROONIAN }.associate { it.dish.id to it.dish.name },
                photosFound = pictured.count { it.dish.photoCredit != null },
                withoutPhoto = hidden.map {
                    NoPhotoRecipe(
                        id = it.dish.id,
                        name = it.dish.name,
                        source = it.origins.firstOrNull()?.source.orEmpty(),
                    )
                },
                untranslated = shown.filter { it.texts.isEmpty() }.map {
                    NoPhotoRecipe(
                        id = it.dish.id,
                        name = it.dish.name,
                        source = it.origins.firstOrNull()?.source.orEmpty(),
                    )
                },
                total = shown.size,
            ),
        )
    }

    /**
     * Returns the [recipe] with its [text] in the other language, or as it is without a text, or with one written for
     * another version of the recipe (a line or a step more or less).
     */
    private fun Recipe.withText(text: RecipeText?): Recipe = text?.takeIf {
        it.lines.size == ingredients.size && it.steps.size == steps.size && it.language != dish.language
    }
        ?.let { copy(texts = listOf(it)) }
        ?: this

    /**
     * Returns the [recipe] with a photo from Wikimedia Commons and its credit when its source gave none, searched by
     * its names and those of the [inputs]; the [recipe] as it is when it has a photo or none is found.
     */
    private suspend fun withPhoto(recipe: Recipe, inputs: BuildInputs): Recipe = if (recipe.dish.photoUrl == null) {
        val names = photoNamesOf(
            name = recipe.dish.name,
            others = inputs.photoNames[recipe.dish.id].orEmpty(),
            areas = inputs.areas,
        )
        photos.find(names)
            ?.let { recipe.copy(dish = recipe.dish.copy(photoUrl = it.url, photoCredit = it.credit)) }
            ?: recipe.also { log("No photo for ${it.dish.name}") }
    } else {
        recipe
    }

    /** Returns whether every line of the [recipe] has an ingredient and grams, so its nutrition is complete. */
    private fun isComplete(recipe: Recipe): Boolean = recipe.ingredients.isNotEmpty() &&
        recipe.ingredients.all { it.gramsPerPortion == 0.0 || it.ingredientId != null && it.gramsPerPortion != null }
}
