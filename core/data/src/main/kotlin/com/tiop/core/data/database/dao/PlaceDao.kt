package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.PlaceEntity
import kotlinx.coroutines.flow.Flow

/** The places where the user buys meals. */
@Dao
internal interface PlaceDao {
    /** The places of [userId], by name, again after each change. */
    @Query("SELECT * FROM places WHERE userId = :userId ORDER BY name")
    fun observe(userId: String): Flow<List<PlaceEntity>>

    /** Saves the [place], replacing the one of the same identifier: meals keep its identifier only. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(place: PlaceEntity)
}
