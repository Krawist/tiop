package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.MealLogEntity
import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** The meals the user ate. */
@Dao
internal interface MealDao {
    /** The meals of [userId] eaten from [from] included to [to] excluded, by time, again after each change. */
    @Query("SELECT * FROM meal_logs WHERE userId = :userId AND eatenAt >= :from AND eatenAt < :to ORDER BY eatenAt")
    fun observeBetween(userId: String, from: Instant, to: Instant): Flow<List<MealLogEntity>>

    /** The meals of [userId] bought at the place [placeId], by time, again after each change. */
    @Query("SELECT * FROM meal_logs WHERE userId = :userId AND placeId = :placeId ORDER BY eatenAt")
    fun observeAt(userId: String, placeId: String): Flow<List<MealLogEntity>>

    /** Returns the meal [id] of [userId], or `null` when there is none. */
    @Query("SELECT * FROM meal_logs WHERE userId = :userId AND id = :id")
    suspend fun get(userId: String, id: String): MealLogEntity?

    /** Saves the [meal], replacing the one of the same ID: no other row depends on a meal. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(meal: MealLogEntity)

    /** Deletes the meal [id] of [userId]. */
    @Query("DELETE FROM meal_logs WHERE userId = :userId AND id = :id")
    suspend fun delete(userId: String, id: String)
}
