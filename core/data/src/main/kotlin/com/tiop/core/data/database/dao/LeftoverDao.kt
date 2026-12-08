package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.LeftoverEntity
import kotlinx.coroutines.flow.Flow

/** What is left of the dishes the user cooked. */
@Dao
internal interface LeftoverDao {
    /** The leftovers of [userId], the first to spoil first, again after each change. */
    @Query("SELECT * FROM leftovers WHERE userId = :userId ORDER BY goodUntil")
    fun observe(userId: String): Flow<List<LeftoverEntity>>

    /** Returns the leftover of the dish [dishId] of [userId], or `null` when there is none. */
    @Query("SELECT * FROM leftovers WHERE userId = :userId AND dishId = :dishId")
    suspend fun get(userId: String, dishId: String): LeftoverEntity?

    /** Saves the [leftover], replacing the one of the same dish: no other row depends on a leftover. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(leftover: LeftoverEntity)

    /** Deletes the leftover of the dish [dishId] of [userId]. */
    @Query("DELETE FROM leftovers WHERE userId = :userId AND dishId = :dishId")
    suspend fun delete(userId: String, dishId: String)
}
