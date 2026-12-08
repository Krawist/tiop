package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.ExclusionEntity
import kotlinx.coroutines.flow.Flow

/** The foods a user never wants in a dish. */
@Dao
internal interface ExclusionDao {
    /** The exclusions of [userId] with the name of their ingredient, by name, again after each change. */
    @Query(
        "SELECT exclusions.ingredientId, ingredients.name AS ingredientName, exclusions.preparation, " +
            "exclusions.groupName FROM exclusions " +
            "JOIN ingredients ON ingredients.id = exclusions.ingredientId " +
            "WHERE exclusions.userId = :userId ORDER BY ingredients.name",
    )
    fun observeExclusions(userId: String): Flow<List<ExclusionRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exclusions: List<ExclusionEntity>)

    @Query("DELETE FROM exclusions WHERE id IN (:ids)")
    suspend fun delete(ids: Collection<String>)
}
