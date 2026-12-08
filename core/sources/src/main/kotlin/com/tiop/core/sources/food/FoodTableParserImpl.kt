package com.tiop.core.sources.food

import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Nutrient
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

private const val ENGLISH = "en"

// The source of the ingredients of each table, by its ID.
private val Sources = mapOf("fao" to IngredientSource.Fao, "usda" to IngredientSource.Usda)

/** Default implementation for [FoodTableParser]. Public so that the app's Hilt modules and the tools can use it. */
@Singleton
class FoodTableParserImpl @Inject constructor() : FoodTableParser {
    override fun parse(text: String): FoodTable {
        val file = Json.decodeFromString<FoodTableFile>(text)
        val source = Sources[file.id] ?: IngredientSource.Fao
        return FoodTable(
            version = file.version,
            id = file.id,
            source = file.source,
            ingredients = file.foods.map { it.toIngredient(table = file.id, source = source) },
            aliases = file.foods.map {
                IngredientAlias(
                    name = it.englishName,
                    language = ENGLISH,
                    ingredientId = ingredientId(table = file.id, code = it.code),
                )
            },
        )
    }
}

/** Returns the identifier of the ingredient of the [code] in the [table], such as « fao-04_057 ». */
private fun ingredientId(table: String, code: String) = "$table-$code"

/** Reads this row of the [table] and creates its [Ingredient] from the [source], leaving the blank amounts out. */
private fun FoodTableRow.toIngredient(table: String, source: IngredientSource) = Ingredient(
    id = ingredientId(table = table, code = code),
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
    densityGramsPerMl = density,
    pieceGrams = pieceGrams,
    source = source,
    sourceCode = code,
)
