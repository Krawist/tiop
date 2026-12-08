package com.tiop.core.data.catalogue

import com.tiop.core.data.database.dao.IngredientDao
import com.tiop.core.data.database.entity.IngredientAliasEntity
import com.tiop.core.data.database.entity.IngredientEntity
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientAlias
import com.tiop.core.engine.model.Nutrient
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [IngredientRepository]. */
@Singleton
internal class IngredientRepositoryImpl @Inject constructor(private val dao: IngredientDao) : IngredientRepository {
    override suspend fun save(ingredients: Collection<Ingredient>) {
        dao.saveIngredients(ingredients.map { it.toEntity() })
    }

    override suspend fun saveAliases(aliases: Collection<IngredientAlias>) {
        dao.saveAliases(
            aliases.map {
                IngredientAliasEntity(
                    name = it.name.lowercase(),
                    language = it.language,
                    ingredientId = it.ingredientId,
                )
            },
        )
    }

    override suspend fun get(id: String): Ingredient? = dao.get(id)?.toIngredient()

    // In chunks: SQLite before Android 11 takes at most 999 values in one query.
    override suspend fun getAll(ids: Collection<String>): Collection<Ingredient> =
        ids.distinct().chunked(QUERY_CHUNK).flatMap { chunk -> dao.getAll(chunk).map { it.toIngredient() } }

    override suspend fun search(text: String, limit: Int): List<Ingredient> =
        dao.search(text = text.trim(), limit = limit).map { it.toIngredient() }

    override suspend fun findByAlias(name: String): Collection<Ingredient> =
        dao.findByAlias(name.trim().lowercase()).map { it.toIngredient() }

    private companion object {
        const val QUERY_CHUNK = 500
    }
}

/** Reads this ingredient and creates the row that stores it, one column per nutrient. */
private fun Ingredient.toEntity() = IngredientEntity(
    id = id,
    userId = null,
    name = name,
    category = category,
    energyKcal = nutrients[Nutrient.Energy],
    proteinGrams = nutrients[Nutrient.Protein],
    carbohydratesGrams = nutrients[Nutrient.Carbohydrates],
    fatGrams = nutrients[Nutrient.Fat],
    fibreGrams = nutrients[Nutrient.Fibre],
    saltGrams = nutrients[Nutrient.Salt],
    sugarsGrams = sugars,
    ironMg = nutrients[Nutrient.Iron],
    calciumMg = nutrients[Nutrient.Calcium],
    vitaminCMg = nutrients[Nutrient.VitaminC],
    potassiumMg = nutrients[Nutrient.Potassium],
    addedSugar = addedSugar,
    densityGramsPerMl = densityGramsPerMl,
    pieceGrams = pieceGrams,
    source = source,
    sourceCode = sourceCode,
)

/** Reads this stored ingredient and creates its [Ingredient], leaving the unknown nutrients out of its map. */
private fun IngredientEntity.toIngredient() = Ingredient(
    id = id,
    name = name,
    category = category,
    nutrients = listOf(
        Nutrient.Energy to energyKcal,
        Nutrient.Protein to proteinGrams,
        Nutrient.Carbohydrates to carbohydratesGrams,
        Nutrient.Fat to fatGrams,
        Nutrient.Fibre to fibreGrams,
        Nutrient.Salt to saltGrams,
        Nutrient.Iron to ironMg,
        Nutrient.Calcium to calciumMg,
        Nutrient.VitaminC to vitaminCMg,
        Nutrient.Potassium to potassiumMg,
    ).mapNotNull { (nutrient, amount) -> amount?.let { nutrient to it } }.toMap(),
    sugars = sugarsGrams,
    addedSugar = addedSugar,
    densityGramsPerMl = densityGramsPerMl,
    pieceGrams = pieceGrams,
    source = source,
    sourceCode = sourceCode,
)
