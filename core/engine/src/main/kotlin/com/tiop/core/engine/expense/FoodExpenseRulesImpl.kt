package com.tiop.core.engine.expense

import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

// An older expense is forgotten: the user no longer remembers what they ate.
private val AskedFor = Duration.ofDays(3)

/** Default implementation for [FoodExpenseRules]. */
@Singleton
class FoodExpenseRulesImpl @Inject constructor() : FoodExpenseRules {
    override fun toAsk(expenses: Collection<FoodExpense>, now: Instant): List<FoodExpense> = expenses
        .filter {
            it.kind == FoodExpenseKind.Restaurant &&
                it.state == FoodExpenseState.Pending &&
                it.mealId == null &&
                it.spentAt.isAfter(now.minus(AskedFor))
        }
        .sortedBy { it.spentAt }
}
