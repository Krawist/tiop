package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseRules
import java.time.Clock
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// The first read goes back a week: what is older is not asked anyway.
private val FirstRead = Duration.ofDays(7)

/** Default implementation for [CauriExpenses]. */
@Singleton
internal class CauriExpensesImpl @Inject constructor(
    private val link: CauriLink,
    private val repository: FoodExpenseRepository,
    private val rules: FoodExpenseRules,
    private val clock: Clock,
) : CauriExpenses {
    override val toAsk: Flow<List<FoodExpense>> =
        repository.expenses.map { rules.toAsk(expenses = it, now = clock.instant()) }

    override suspend fun sync() {
        val since = repository.latest() ?: clock.instant().minus(FirstRead)
        link.foodExpenses(since)?.let { repository.saveNew(it) }
    }

    override suspend fun get(id: String): FoodExpense? = repository.get(id)

    override suspend fun answer(id: String, mealId: String) {
        repository.answer(id = id, mealId = mealId)
        link.linkMeal(expenseId = id, mealId = mealId)
    }

    override suspend fun dismiss(id: String) {
        repository.dismiss(id)
    }
}
