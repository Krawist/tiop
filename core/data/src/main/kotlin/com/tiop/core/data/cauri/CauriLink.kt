package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** Talks with Cauri on the phone, as `docs/cauri-link.md` describes. */
interface CauriLink {
    /** Where the link stands, again after the user turns it on or off. */
    val status: Flow<CauriStatus>

    /** Turns the link [on] or off; it works only while Cauri lets Tiop in. */
    suspend fun setLinked(on: Boolean)

    /** Sends the [expense] to Cauri as pending. Returns whether it was sent: only while the link is on. */
    suspend fun sendPendingExpense(expense: PendingExpense): Boolean

    /**
     * Reads the food expenses Cauri knows, paid since [since], the oldest first, as pending. Returns `null` while the
     * link is off or Cauri cannot be read.
     */
    suspend fun foodExpenses(since: Instant): List<FoodExpense>?

    /**
     * Tells Cauri the expense [expenseId] is the meal [mealId], so it is not asked again; nothing while the link is
     * off.
     */
    suspend fun linkMeal(expenseId: String, mealId: String)
}
