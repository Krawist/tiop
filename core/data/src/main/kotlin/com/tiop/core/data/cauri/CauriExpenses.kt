package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import kotlinx.coroutines.flow.Flow

/** The food expenses of Cauri that Tiop asks about: « C'était quoi ? ». */
interface CauriExpenses {
    /** The expenses to ask about now, the oldest first, again after each change. */
    val toAsk: Flow<List<FoodExpense>>

    /** Reads the food expenses Cauri gained since the last read, or the last week at first, and keeps them. */
    suspend fun sync()

    /** Returns the expense [id], or `null` when there is none. */
    suspend fun get(id: String): FoodExpense?

    /** Links the expense [id] to the meal [mealId] the user logged for it, in Tiop and in Cauri. */
    suspend fun answer(id: String, mealId: String)

    /** Remembers that the expense [id] was not a meal, so it is not asked again. */
    suspend fun dismiss(id: String)
}
