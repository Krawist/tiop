package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.tiop.core.data.database.entity.IngredientAliasEntity
import com.tiop.core.data.database.entity.IngredientEntity

/** The ingredients and their other names. */
@Dao
internal interface IngredientDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIngredients(ingredients: List<IngredientEntity>)

    @Update
    suspend fun updateIngredients(ingredients: List<IngredientEntity>)

    /**
     * Adds the [ingredients] and updates those already there. A replace would delete them first, and so unlink the
     * dishes that use them.
     */
    @Transaction
    suspend fun saveIngredients(ingredients: List<IngredientEntity>) {
        insertIngredients(ingredients)
        updateIngredients(ingredients)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAliases(aliases: List<IngredientAliasEntity>)

    @Query("SELECT * FROM ingredients WHERE id = :id")
    suspend fun get(id: String): IngredientEntity?

    @Query("SELECT * FROM ingredients WHERE id IN (:ids)")
    suspend fun getAll(ids: Collection<String>): List<IngredientEntity>

    /** The ingredients whose name or other name contains [text], by name, at most [limit]. */
    @Query(
        "SELECT DISTINCT ingredients.* FROM ingredients " +
            "LEFT JOIN ingredient_aliases ON ingredient_aliases.ingredientId = ingredients.id " +
            "WHERE ingredients.name LIKE '%' || :text || '%' OR ingredient_aliases.name LIKE '%' || :text || '%' " +
            "ORDER BY ingredients.name LIMIT :limit",
    )
    suspend fun search(text: String, limit: Int): List<IngredientEntity>

    /** The ingredients one of whose other names is exactly [name], in lower case. */
    @Query(
        "SELECT ingredients.* FROM ingredients " +
            "JOIN ingredient_aliases ON ingredient_aliases.ingredientId = ingredients.id " +
            "WHERE ingredient_aliases.name = :name",
    )
    suspend fun findByAlias(name: String): List<IngredientEntity>
}
