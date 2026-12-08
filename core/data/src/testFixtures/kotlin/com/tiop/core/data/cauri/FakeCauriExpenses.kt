package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import kotlinx.coroutines.flow.MutableStateFlow

/** A [CauriExpenses] that gives what the test sets and keeps the answers, for the tests of other modules. */
class FakeCauriExpenses : CauriExpenses {
    override val toAsk = MutableStateFlow<List<FoodExpense>>(emptyList())

    /** The answers, expense ID to meal ID. */
    val answered = mutableListOf<Pair<String, String>>()

    /** The expenses dismissed. */
    val dismissed = mutableListOf<String>()

    override suspend fun sync() = Unit

    override suspend fun get(id: String): FoodExpense? = toAsk.value.find { it.id == id }

    override suspend fun answer(id: String, mealId: String) {
        answered += id to mealId
        toAsk.value = toAsk.value.filterNot { it.id == id }
    }

    override suspend fun dismiss(id: String) {
        dismissed += id
        toAsk.value = toAsk.value.filterNot { it.id == id }
    }
}
