package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** Keeps the food expenses read from Cauri and what the user answered about each. */
interface FoodExpenseRepository {
    /** Every [FoodExpense] kept, the oldest first, again after each change. */
    val expenses: Flow<List<FoodExpense>>

    /** Returns the expense [id], or `null` when there is none. */
    suspend fun get(id: String): FoodExpense?

    /** Returns when the latest expense kept was paid, or `null` when none is kept. */
    suspend fun latest(): Instant?

    /** Keeps the [expenses] not kept yet; those already kept stay as they are, with what the user answered. */
    suspend fun saveNew(expenses: Collection<FoodExpense>)

    /** Links the expense [id] to the meal [mealId] the user logged for it. */
    suspend fun answer(id: String, mealId: String)

    /** Remembers that the expense [id] was not a meal, so it is not asked again. */
    suspend fun dismiss(id: String)
}
