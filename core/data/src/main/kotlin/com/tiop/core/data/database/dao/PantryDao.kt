package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.PantryItemEntity
import kotlinx.coroutines.flow.Flow

/** The foods of « Ton frigo ». */
@Dao
internal interface PantryDao {
    /** The foods of [userId], by label, again after each change. */
    @Query("SELECT * FROM pantry_items WHERE userId = :userId ORDER BY label")
    fun observe(userId: String): Flow<List<PantryItemEntity>>

    /** Saves the [items], replacing those of the same ingredients: no other row depends on them. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(items: List<PantryItemEntity>)

    /** Marks the foods of [ingredientIds] of [userId] there or not, as [present] says. */
    @Query("UPDATE pantry_items SET present = :present WHERE userId = :userId AND ingredientId IN (:ingredientIds)")
    suspend fun setPresent(userId: String, ingredientIds: List<String>, present: Boolean)

    /** Marks gone the foods of [userId] that the lines of the dish [dishId] use. */
    @Query(
        "UPDATE pantry_items SET present = 0 WHERE userId = :userId AND ingredientId IN " +
            "(SELECT ingredientId FROM dish_ingredients WHERE dishId = :dishId AND ingredientId IS NOT NULL)",
    )
    suspend fun useUp(userId: String, dishId: String)
}
