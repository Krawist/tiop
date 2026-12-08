package com.tiop.feature.today

import java.time.Instant

/**
 * « C'était quoi ? »: a food expense of Cauri with no meal yet.
 *
 * @property expenseId Cauri's identifier of the expense.
 * @property amountFcfa What was paid, in CFA francs.
 * @property spentAt When it was paid.
 * @property merchant The name of the place; `null` when Cauri does not know it.
 * @property placeId The place of Tiop with that name; `null` when there is none.
 */
internal data class ExpenseQuestion(
    val expenseId: String,
    val amountFcfa: Int,
    val spentAt: Instant,
    val merchant: String?,
    val placeId: String?,
)
