package com.tiop.core.data.discover

import android.util.Log
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.normalize.RecipeNormalizer
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.sources.catalogue.AliasTable
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

// A search keeps a few recipes per source: they are fetched in full, one request each for the Wikibooks Cookbook.
private const val RESULTS_PER_SOURCE = 5
private const val TAG = "RecipeDiscovery"

/**
 * Default implementation for [RecipeDiscovery]. The recipes are normalized on the phone with the alias table, then the
 * model for the lines no alias knows when a Claude key is saved; a line still unknown stays unmatched, and the recipe
 * shows « Nutrition inconnue » until it is fixed. With the key, the model also translates them into French and English.
 */
@Singleton
internal class RecipeDiscoveryImpl @Inject constructor(
    private val sources: DiscoverySources,
    private val normalizer: RecipeNormalizer,
    private val aliasTable: AliasTable,
    private val models: DiscoveryModels,
    private val ingredients: IngredientRepository,
    private val dishes: DishRepository,
) : RecipeDiscovery {
    // Read once, when first needed: the table is a resource of a few hundred entries.
    private val aliases by lazy { aliasTable.load() }

    override suspend fun search(text: String): DiscoveryResult = reaching {
        sources.active().flatMap { it.search(text).take(RESULTS_PER_SOURCE) }.map { keepAside(it) }
    }

    override suspend fun discover(): DiscoveryResult = reaching {
        listOfNotNull(sources.active().shuffled().firstNotNullOfOrNull { it.random() }?.let { keepAside(it) })
    }

    override suspend fun setAside(recipe: RawRecipe): String = keepAside(recipe)

    override suspend fun refresh(count: Int) {
        reaching { (1..count).mapNotNull { sources.active().randomOrNull()?.random()?.let { keepAside(it) } } }
    }

    /** Runs the [fetch] of recipes on the sources, and gives [DiscoveryResult.Offline] when they cannot be reached. */
    private suspend fun reaching(fetch: suspend () -> List<String>): DiscoveryResult = try {
        DiscoveryResult.Found(fetch().distinct())
    } catch (e: IOException) {
        Log.w(TAG, "The sources cannot be reached", e)
        DiscoveryResult.Offline
    }

    /**
     * Normalizes the [raw] recipe and keeps it aside, tagged as discovered; a dish the phone already has, kept or
     * edited by the user, is left as it is. Returns its dish.
     */
    private suspend fun keepAside(raw: RawRecipe): String {
        val picks = models.picker.picks(normalizer.unmatchedNames(raw = raw, aliases = aliases))
        val ids = (aliases.mapNotNull { it.ingredientId } + picks.values).distinct()
        val known = ingredients.getAll(ids).associateBy { it.id }
        val recipe: Recipe = normalizer.normalize(
            raw = raw,
            aliases = aliases,
            ingredients = known,
            picks = picks,
        ).recipe
        val id = recipe.dish.id
        if (dishes.getRecipe(id) == null) {
            val translated = models.translator.translated(recipe)
            dishes.saveRecipe(
                translated.copy(
                    dish = translated.dish.copy(
                        tags =
                        translated.dish.tags + DishTags.DISCOVERED,
                    ),
                ),
            )
        }
        return id
    }
}
