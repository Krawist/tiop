package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.ShoppingMarkEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** What the user did with the items of the shopping lists. */
@Dao
internal interface ShoppingDao {
    /** The marks of [userId] for the week of [weekStart], again after each change. */
    @Query("SELECT * FROM shopping_marks WHERE userId = :userId AND weekStart = :weekStart")
    fun observeWeek(userId: String, weekStart: LocalDate): Flow<List<ShoppingMarkEntity>>

    /** Saves the [mark], in place of the one of its item. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(mark: ShoppingMarkEntity)

    /** Forgets the item [key] of the week of [weekStart]. */
    @Query("DELETE FROM shopping_marks WHERE userId = :userId AND weekStart = :weekStart AND `key` = :key")
    suspend fun delete(userId: String, weekStart: LocalDate, key: String)
}
