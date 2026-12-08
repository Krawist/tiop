package com.tiop.core.engine.expense

import java.time.Instant

/** Which food expenses of Cauri Tiop asks about. */
interface FoodExpenseRules {
    /**
     * Reads the [expenses] and returns those to ask « C'était quoi ? » about at [now]: the restaurant expenses not
     * answered, of the last three days, the oldest first.
     */
    fun toAsk(expenses: Collection<FoodExpense>, now: Instant): List<FoodExpense>
}
