package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.tiop.core.data.database.entity.DishEntity
import com.tiop.core.data.database.entity.DishIngredientEntity
import com.tiop.core.data.database.entity.DishStepEntity
import com.tiop.core.data.database.entity.DishTextEntity
import com.tiop.core.data.database.entity.RecipeOriginEntity
import kotlinx.coroutines.flow.Flow

/** The dishes of a catalogue, with their ingredients, steps and origins. */
// One query per part of a recipe.
@Suppress("TooManyFunctions")
@Dao
internal interface DishDao {
    /** The dishes of [userId] that were not removed, by name, again after each change. */
    @Query("SELECT * FROM dishes WHERE userId = :userId AND userRemoved = 0 ORDER BY name")
    fun observeDishes(userId: String): Flow<List<DishEntity>>

    /** The ingredient lines of the dishes of [userId] that were not removed, again after each change. */
    @Query(
        "SELECT dish_ingredients.* FROM dish_ingredients JOIN dishes ON dishes.id = dish_ingredients.dishId " +
            "WHERE dishes.userId = :userId AND dishes.userRemoved = 0 ORDER BY dishId, position",
    )
    fun observeIngredientLines(userId: String): Flow<List<DishIngredientEntity>>

    /** The primary origins of the dishes of [userId] that were not removed, again after each change. */
    @Query(
        "SELECT recipe_origins.* FROM recipe_origins JOIN dishes ON dishes.id = recipe_origins.dishId " +
            "WHERE dishes.userId = :userId AND dishes.userRemoved = 0 AND recipe_origins.position = 0",
    )
    fun observePrimaryOrigins(userId: String): Flow<List<RecipeOriginEntity>>

    @Query("SELECT * FROM dishes WHERE id = :id")
    suspend fun get(id: String): DishEntity?

    @Query("SELECT * FROM dish_ingredients WHERE dishId = :dishId ORDER BY position")
    suspend fun getIngredients(dishId: String): List<DishIngredientEntity>

    @Query("SELECT * FROM dish_steps WHERE dishId = :dishId ORDER BY position")
    suspend fun getSteps(dishId: String): List<DishStepEntity>

    @Query("SELECT * FROM dish_texts WHERE dishId = :dishId")
    suspend fun getTexts(dishId: String): List<DishTextEntity>

    @Query("SELECT dish_texts.* FROM dish_texts JOIN dishes ON dishes.id = dish_texts.dishId WHERE userId = :userId")
    fun observeTexts(userId: String): Flow<List<DishTextEntity>>

    @Query("SELECT * FROM recipe_origins WHERE dishId = :dishId ORDER BY position")
    suspend fun getOrigins(dishId: String): List<RecipeOriginEntity>

    /** How many ingredient lines of the dish [dishId] are not matched to an ingredient. */
    @Query("SELECT COUNT(*) FROM dish_ingredients WHERE dishId = :dishId AND ingredientId IS NULL")
    suspend fun countUnmatched(dishId: String): Int

    @Query("UPDATE dishes SET userRemoved = :removed WHERE id = :id")
    suspend fun setRemoved(id: String, removed: Boolean)

    // A dish a meal or a leftover uses stays: deleting it would delete them too.
    @Query(
        "DELETE FROM dishes WHERE id IN (:ids) AND id NOT IN (SELECT dishId FROM meal_logs) " +
            "AND id NOT IN (SELECT dishId FROM leftovers)",
    )
    suspend fun deleteUnused(ids: List<String>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDish(dish: DishEntity)

    @Update
    suspend fun updateDish(dish: DishEntity)

    @Query("DELETE FROM dish_ingredients WHERE dishId = :dishId")
    suspend fun deleteIngredients(dishId: String)

    @Insert
    suspend fun insertIngredients(ingredients: List<DishIngredientEntity>)

    @Query("DELETE FROM dish_steps WHERE dishId = :dishId")
    suspend fun deleteSteps(dishId: String)

    @Insert
    suspend fun insertSteps(steps: List<DishStepEntity>)

    @Query("DELETE FROM recipe_origins WHERE dishId = :dishId")
    suspend fun deleteOrigins(dishId: String)

    @Insert
    suspend fun insertOrigins(origins: List<RecipeOriginEntity>)

    @Query("DELETE FROM dish_texts WHERE dishId = :dishId")
    suspend fun deleteTexts(dishId: String)

    @Insert
    suspend fun insertTexts(texts: List<DishTextEntity>)

    /**
     * Saves a dish with its [ingredients], [steps], [origins] and [texts] in other languages, replacing those it
     * had. The dish is updated in place
     * rather than replaced, so that the meals logged with it keep it.
     */
    @Transaction
    suspend fun saveRecipe(
        dish: DishEntity,
        ingredients: List<DishIngredientEntity>,
        steps: List<DishStepEntity>,
        origins: List<RecipeOriginEntity>,
        texts: List<DishTextEntity>,
    ) {
        insertDish(dish)
        updateDish(dish)
        deleteIngredients(dish.id)
        insertIngredients(ingredients)
        deleteSteps(dish.id)
        insertSteps(steps)
        deleteOrigins(dish.id)
        insertOrigins(origins)
        deleteTexts(dish.id)
        insertTexts(texts)
    }
}
