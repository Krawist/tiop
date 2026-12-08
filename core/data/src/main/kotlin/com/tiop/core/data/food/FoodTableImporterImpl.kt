package com.tiop.core.data.food

import android.util.Log
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

/** Default implementation for [FoodTableImporter]. */
@Singleton
internal class FoodTableImporterImpl @Inject constructor(
    private val reader: FoodTableReader,
    private val ingredients: IngredientRepository,
    private val preferences: UserPreferencesRepository,
) : FoodTableImporter {
    override suspend fun importIfNeeded(): Boolean {
        val table = Json.decodeFromString<FoodTableFile>(reader.read())
        val needed = table.version > preferences.foodTableVersion.first()
        if (needed) {
            Log.i(TAG, "Importing ${table.foods.size} foods of ${table.source}, version ${table.version}")
            table.foods.chunked(CHUNK).forEach { rows ->
                ingredients.save(rows.map { it.toIngredient() })
                ingredients.saveAliases(
                    rows.map {
                        IngredientAlias(name = it.englishName, language = ENGLISH, ingredientId = ingredientId(it.code))
                    },
                )
            }
            preferences.setFoodTableVersion(table.version)
        }
        return needed
    }

    private companion object {
        const val TAG = "FoodTableImporter"
        const val ENGLISH = "en"

        // Saved by groups of rows: one transaction each, so the import never holds the database for long.
        const val CHUNK = 200
    }
}

/** Returns the identifier of the ingredient of the FAO [code], such as « fao-04_057 ». */
private fun ingredientId(code: String) = "fao-$code"

/** Reads this row of the table and creates its [Ingredient], leaving the blank amounts out. */
private fun FoodTableRow.toIngredient() = Ingredient(
    id = ingredientId(code),
    name = name,
    category = IngredientCategory.entries.firstOrNull { it.name == category } ?: IngredientCategory.Other,
    nutrients = listOf(
        Nutrient.Energy to energyKcal,
        Nutrient.Protein to protein,
        Nutrient.Carbohydrates to carbohydrates,
        Nutrient.Fat to fat,
        Nutrient.Fibre to fibre,
        Nutrient.Salt to salt,
        Nutrient.Iron to iron,
        Nutrient.Calcium to calcium,
        Nutrient.VitaminC to vitaminC,
        Nutrient.Potassium to potassium,
    ).mapNotNull { (nutrient, amount) -> amount?.let { nutrient to it } }.toMap(),
    sugars = sugars,
    addedSugar = addedSugar,
    densityGramsPerMl = null,
    pieceGrams = null,
    source = IngredientSource.Fao,
    sourceCode = code,
)
