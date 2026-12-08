package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.PlanChoiceEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** What the user chose for the days of the plan. */
@Dao
internal interface PlanDao {
    /** The choices of [userId] from [from] on, again after each change. */
    @Query("SELECT * FROM plan_choices WHERE userId = :userId AND date >= :from")
    fun observeFrom(userId: String, from: LocalDate): Flow<List<PlanChoiceEntity>>

    /** Saves the [choice], in place of the one of its day. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(choice: PlanChoiceEntity)

    /** Forgets the choice of [userId] for [date]: the proposal comes back. */
    @Query("DELETE FROM plan_choices WHERE userId = :userId AND date = :date")
    suspend fun delete(userId: String, date: LocalDate)
}
