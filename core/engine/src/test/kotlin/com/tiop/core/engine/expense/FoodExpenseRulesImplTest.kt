package com.tiop.core.engine.expense

import io.kotest.matchers.collections.shouldContainExactly
import java.time.Instant
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class FoodExpenseRulesImplTest {
    private val rules = FoodExpenseRulesImpl()

    @Nested
    inner class ToAsk {
        @Test
        fun `should ask about the restaurant expenses not answered of the last three days, the oldest first`() {
            // given
            val expenses = listOf(
                expense(id = "my-id-1", spentAt = "2026-12-08T12:00:00Z"),
                expense(id = "my-id-2", spentAt = "2026-12-07T12:00:00Z"),
                expense(id = "my-id-3", spentAt = "2026-12-01T12:00:00Z"),
                expense(id = "my-id-4", spentAt = "2026-12-08T10:00:00Z", kind = FoodExpenseKind.Groceries),
                expense(id = "my-id-5", spentAt = "2026-12-08T09:00:00Z", state = FoodExpenseState.Dismissed),
                expense(id = "my-id-6", spentAt = "2026-12-08T08:00:00Z", mealId = "my-meal-id"),
            )

            // when
            val asked = rules.toAsk(expenses = expenses, now = Instant.parse("2026-12-08T20:00:00Z"))

            // then
            asked.map { it.id } shouldContainExactly listOf("my-id-2", "my-id-1")
        }
    }

    /** Returns a restaurant expense [id] paid at [spentAt], pending unless said otherwise. */
    private fun expense(
        id: String,
        spentAt: String,
        kind: FoodExpenseKind = FoodExpenseKind.Restaurant,
        state: FoodExpenseState = FoodExpenseState.Pending,
        mealId: String? = null,
    ) = FoodExpense(
        id = id,
        amountFcfa = 1500,
        spentAt = Instant.parse(spentAt),
        merchant = null,
        kind = kind,
        state = state,
        mealId = mealId,
    )
}
