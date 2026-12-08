package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.DayActivityEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** What Samsung Health knew of the user's effort, day by day. */
@Dao
internal interface DayActivityDao {
    /** The days of [userId] from [from] to [to] included, by date, again after each change. */
    @Query("SELECT * FROM day_activities WHERE userId = :userId AND date BETWEEN :from AND :to ORDER BY date")
    fun observeBetween(userId: String, from: LocalDate, to: LocalDate): Flow<List<DayActivityEntity>>

    /** Saves the [days], replacing what was read before for the same days. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(days: List<DayActivityEntity>)
}
