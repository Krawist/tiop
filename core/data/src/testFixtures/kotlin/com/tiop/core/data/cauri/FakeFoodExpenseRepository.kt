package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseState
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [FoodExpenseRepository] in memory, for the tests of other modules. */
class FakeFoodExpenseRepository : FoodExpenseRepository {
    /** The expenses kept, by identifier. */
    val saved = MutableStateFlow<Map<String, FoodExpense>>(emptyMap())

    override val expenses = saved.map { all -> all.values.sortedBy { it.spentAt } }

    override suspend fun get(id: String): FoodExpense? = saved.value[id]

    override suspend fun latest(): Instant? = saved.value.values.maxOfOrNull { it.spentAt }

    override suspend fun saveNew(expenses: Collection<FoodExpense>) {
        saved.value = expenses.associateBy { it.id } + saved.value
    }

    override suspend fun answer(id: String, mealId: String) {
        saved.value[id]?.let { saved.value += id to it.copy(state = FoodExpenseState.Answered, mealId = mealId) }
    }

    override suspend fun dismiss(id: String) {
        saved.value[id]?.let { saved.value += id to it.copy(state = FoodExpenseState.Dismissed) }
    }
}
