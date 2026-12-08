package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.MorningAnswerEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** The answers to the morning question. */
@Dao
internal interface MorningAnswerDao {
    /** The answers of [userId] from [from] to [to] included, again after each change. */
    @Query("SELECT * FROM morning_answers WHERE userId = :userId AND date BETWEEN :from AND :to")
    fun observeBetween(userId: String, from: LocalDate, to: LocalDate): Flow<List<MorningAnswerEntity>>

    /** Saves the [answer], replacing the one of the same day: no other row depends on an answer. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(answer: MorningAnswerEntity)
}
