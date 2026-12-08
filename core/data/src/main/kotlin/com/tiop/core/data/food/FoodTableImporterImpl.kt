package com.tiop.core.data.food

import android.util.Log
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.sources.food.FoodTable
import com.tiop.core.sources.food.FoodTableParser
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Default implementation for [FoodTableImporter]. */
@Singleton
internal class FoodTableImporterImpl @Inject constructor(
    private val reader: FoodTableReader,
    private val parser: FoodTableParser,
    private val ingredients: IngredientRepository,
    private val preferences: UserPreferencesRepository,
) : FoodTableImporter {
    override suspend fun importIfNeeded(): Boolean =
        reader.read().map { text -> importIfNeeded(parser.parse(text)) }.any { it }

    /** Saves the ingredients and aliases of the [table] when its version is not imported; returns whether it did. */
    private suspend fun importIfNeeded(table: FoodTable): Boolean {
        val needed = table.version > preferences.foodTableVersion(table.id).first()
        if (needed) {
            Log.i(TAG, "Importing ${table.ingredients.size} foods of ${table.source}, version ${table.version}")
            table.ingredients.chunked(CHUNK).zip(table.aliases.chunked(CHUNK)).forEach { (rows, aliases) ->
                ingredients.save(rows)
                ingredients.saveAliases(aliases)
            }
            preferences.setFoodTableVersion(table = table.id, version = table.version)
        }
        return needed
    }

    private companion object {
        const val TAG = "FoodTableImporter"

        // Saved by groups of rows: one transaction each, so the import never holds the database for long.
        const val CHUNK = 200
    }
}
