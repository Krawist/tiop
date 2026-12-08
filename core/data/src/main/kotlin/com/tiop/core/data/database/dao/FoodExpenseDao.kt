package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.FoodExpenseEntity
import com.tiop.core.engine.expense.FoodExpenseState
import kotlinx.coroutines.flow.Flow

/** The food expenses of Cauri that Tiop read. */
@Dao
internal interface FoodExpenseDao {
    /** The expenses of [userId], the oldest first, again after each change. */
    @Query("SELECT * FROM food_expenses WHERE userId = :userId ORDER BY spentAt")
    fun observeAll(userId: String): Flow<List<FoodExpenseEntity>>

    /** Returns the expense [id], or `null` when there is none. */
    @Query("SELECT * FROM food_expenses WHERE id = :id")
    suspend fun get(id: String): FoodExpenseEntity?

    /** Returns when the latest expense of [userId] was paid, in epoch milliseconds, or `null` when there is none. */
    @Query("SELECT MAX(spentAt) FROM food_expenses WHERE userId = :userId")
    suspend fun latestMillis(userId: String): Long?

    /** Saves the [expenses] not saved yet; those already saved keep their state. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNew(expenses: List<FoodExpenseEntity>)

    /** Sets the [state] of the expense [id] and the meal it is linked to. */
    @Query("UPDATE food_expenses SET state = :state, mealId = :mealId WHERE id = :id")
    suspend fun setState(id: String, state: FoodExpenseState, mealId: String?)
}
