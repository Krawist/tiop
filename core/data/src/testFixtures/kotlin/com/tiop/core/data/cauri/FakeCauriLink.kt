package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow

/** A [CauriLink] that keeps what Tiop sends and gives what the test sets, for the tests of other modules. */
class FakeCauriLink : CauriLink {
    override val status = MutableStateFlow(CauriStatus.Connected)

    /** What [foodExpenses] gives; `null` as when Cauri cannot be read. */
    var expenses: List<FoodExpense>? = emptyList()

    /** The times [foodExpenses] was asked from. */
    val readSince = mutableListOf<Instant>()

    /** The expenses sent. */
    val sent = mutableListOf<PendingExpense>()

    /** The links sent, expense ID to meal ID. */
    val linked = mutableListOf<Pair<String, String>>()

    override suspend fun setLinked(on: Boolean) {
        status.value = if (on) CauriStatus.Connected else CauriStatus.Off
    }

    override suspend fun sendPendingExpense(expense: PendingExpense): Boolean {
        val connected = status.value == CauriStatus.Connected
        if (connected) sent += expense
        return connected
    }

    override suspend fun foodExpenses(since: Instant): List<FoodExpense>? {
        readSince += since
        return expenses
    }

    override suspend fun linkMeal(expenseId: String, mealId: String) {
        linked += expenseId to mealId
    }
}
