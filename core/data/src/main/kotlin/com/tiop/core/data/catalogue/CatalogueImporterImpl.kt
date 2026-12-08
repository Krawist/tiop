package com.tiop.core.data.catalogue

import android.util.Log
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.sources.catalogue.Catalogue
import com.tiop.core.sources.catalogue.CatalogueCodec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Default implementation for [CatalogueImporter]. */
@Singleton
internal class CatalogueImporterImpl @Inject constructor(
    private val reader: CatalogueReader,
    private val codec: CatalogueCodec,
    private val dishes: DishRepository,
    private val preferences: UserPreferencesRepository,
) : CatalogueImporter {
    override suspend fun importIfNeeded(): Boolean {
        val catalogue = reader.read()?.let(codec::read)
        val needed = catalogue != null && catalogue.version > preferences.catalogueVersion.first()
        if (catalogue != null && needed) {
            Log.i(TAG, "Importing ${catalogue.recipes.size} recipes, version ${catalogue.version}")
            catalogue.recipes.forEach { recipe ->
                val kept = dishes.getRecipe(recipe.dish.id)?.dish?.let { it.userEdited || it.userRemoved } ?: false
                if (!kept) dishes.saveRecipe(recipe)
            }
            retireDropped(catalogue)
            preferences.setCatalogueVersion(catalogue.version)
        }
        return needed
    }

    /**
     * Retires the dishes of the sources of the [catalogue] that it no longer holds, such as a dish of an area it left
     * out; the dishes of the user, those they edited and the recipes discovered on the phone stay.
     */
    private suspend fun retireDropped(catalogue: Catalogue) {
        val ids = catalogue.recipes.map { it.dish.id }.toSet()
        val sources = catalogue.recipes.flatMap { recipe -> recipe.origins.map { it.source } }.toSet()
        val dropped = dishes.summaries.first()
            .filter { it.source in sources && !it.dish.userEdited && it.dish.id !in ids }
            .map { it.dish.id }
        Log.i(TAG, "Retiring ${dropped.size} dishes the catalogue no longer holds")
        dishes.retire(dropped)
    }

    private companion object {
        const val TAG = "CatalogueImporter"
    }
}
