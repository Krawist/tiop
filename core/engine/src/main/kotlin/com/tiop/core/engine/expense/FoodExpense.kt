package com.tiop.core.engine.expense

import java.time.Instant

/**
 * A food expense Cauri knows, read by Tiop to ask what was eaten.
 *
 * @property id Cauri's identifier of the expense.
 * @property amountFcfa What was paid, in CFA francs.
 * @property spentAt When it was paid.
 * @property merchant The name of the place; `null` when Cauri does not know it.
 * @property kind Where it was paid.
 * @property state Where Tiop stands with it.
 * @property mealId The meal it is linked to; `null` while none is.
 */
data class FoodExpense(
    val id: String,
    val amountFcfa: Int,
    val spentAt: Instant,
    val merchant: String?,
    val kind: FoodExpenseKind,
    val state: FoodExpenseState,
    val mealId: String?,
)
