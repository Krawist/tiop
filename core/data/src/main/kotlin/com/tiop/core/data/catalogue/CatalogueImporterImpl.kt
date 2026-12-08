package com.tiop.core.data.catalogue

import android.util.Log
import com.tiop.core.data.preferences.UserPreferencesRepository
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
            preferences.setCatalogueVersion(catalogue.version)
        }
        return needed
    }

    private companion object {
        const val TAG = "CatalogueImporter"
    }
}
