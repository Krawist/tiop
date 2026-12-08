package com.tiop.core.data.cauri

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.FoodExpenseDao
import com.tiop.core.data.database.entity.FoodExpenseEntity
import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseState
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [FoodExpenseRepository]. */
@Singleton
internal class FoodExpenseRepositoryImpl @Inject constructor(private val dao: FoodExpenseDao) : FoodExpenseRepository {
    override val expenses: Flow<List<FoodExpense>> =
        dao.observeAll(LOCAL_USER_ID).map { expenses -> expenses.map { it.toExpense() } }

    override suspend fun get(id: String): FoodExpense? = dao.get(id)?.toExpense()

    override suspend fun latest(): Instant? = dao.latestMillis(LOCAL_USER_ID)?.let(Instant::ofEpochMilli)

    override suspend fun saveNew(expenses: Collection<FoodExpense>) {
        dao.insertNew(expenses.map { it.toEntity() })
    }

    override suspend fun answer(id: String, mealId: String) {
        dao.setState(id = id, state = FoodExpenseState.Answered, mealId = mealId)
    }

    override suspend fun dismiss(id: String) {
        dao.setState(id = id, state = FoodExpenseState.Dismissed, mealId = null)
    }
}

/** Reads this stored expense and creates its [FoodExpense]. */
private fun FoodExpenseEntity.toExpense() = FoodExpense(
    id = id,
    amountFcfa = amountFcfa,
    spentAt = spentAt,
    merchant = merchant,
    kind = kind,
    state = state,
    mealId = mealId,
)

/** Reads this expense and creates the [FoodExpenseEntity] that stores it for the local user. */
private fun FoodExpense.toEntity() = FoodExpenseEntity(
    id = id,
    userId = LOCAL_USER_ID,
    amountFcfa = amountFcfa,
    spentAt = spentAt,
    merchant = merchant,
    kind = kind,
    state = state,
    mealId = mealId,
)
