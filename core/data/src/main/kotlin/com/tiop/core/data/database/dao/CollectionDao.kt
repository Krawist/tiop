package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.CollectionDishEntity
import com.tiop.core.data.database.entity.CollectionEntity
import kotlinx.coroutines.flow.Flow

/** The collections of recipes and their dishes. */
@Dao
internal interface CollectionDao {
    /** The collections of [userId], by name, again after each change. */
    @Query("SELECT * FROM collections WHERE userId = :userId ORDER BY name")
    fun observeCollections(userId: String): Flow<List<CollectionEntity>>

    /** The dishes of every collection, again after each change. */
    @Query("SELECT * FROM collection_dishes")
    fun observeDishes(): Flow<List<CollectionDishEntity>>

    /** Saves the [collection], in place of the one of its ID. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCollection(collection: CollectionEntity)

    /** Deletes the collection [id]; its dishes stay in the catalogue. */
    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteCollection(id: String)

    /** Puts the dish of [dish] into its collection. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addDish(dish: CollectionDishEntity)

    /** Takes the dish [dishId] out of the collection [collectionId]. */
    @Query("DELETE FROM collection_dishes WHERE collectionId = :collectionId AND dishId = :dishId")
    suspend fun removeDish(collectionId: String, dishId: String)
}
