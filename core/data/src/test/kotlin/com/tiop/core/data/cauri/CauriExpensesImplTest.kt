package com.tiop.core.data.cauri

import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseKind
import com.tiop.core.engine.expense.FoodExpenseRulesImpl
import com.tiop.core.engine.expense.FoodExpenseState
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CauriExpensesImplTest {
    private val link = FakeCauriLink()
    private val repository = FakeFoodExpenseRepository()
    private val expenses = CauriExpensesImpl(
        link = link,
        repository = repository,
        rules = FoodExpenseRulesImpl(),
        clock = Clock.fixed(Instant.parse("2026-12-08T20:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class Sync {
        @Test
        fun `should read the last week at first and keep what Cauri gives`() = runTest {
            // given
            link.expenses = listOf(expense(id = "my-id", spentAt = "2026-12-08T12:00:00Z"))

            // when
            expenses.sync()

            // then
            link.readSince shouldContainExactly listOf(Instant.parse("2026-12-01T20:00:00Z"))
            repository.saved.value.keys shouldContainExactly setOf("my-id")
        }

        @Test
        fun `should read from the latest expense kept`() = runTest {
            // given
            repository.saveNew(listOf(expense(id = "my-id", spentAt = "2026-12-07T12:00:00Z")))

            // when
            expenses.sync()

            // then
            link.readSince shouldContainExactly listOf(Instant.parse("2026-12-07T12:00:00Z"))
        }
    }

    @Nested
    inner class Answer {
        @Test
        fun `should link the expense to the meal in Tiop and in Cauri`() = runTest {
            // given
            repository.saveNew(listOf(expense(id = "my-id", spentAt = "2026-12-08T12:00:00Z")))

            // when
            expenses.answer(id = "my-id", mealId = "my-meal-id")

            // then
            repository.get("my-id").shouldNotBeNull().state shouldBe FoodExpenseState.Answered
            link.linked shouldContainExactly listOf("my-id" to "my-meal-id")
            expenses.toAsk.first().map { it.id } shouldContainExactly emptyList()
        }
    }

    /** Returns a pending restaurant expense [id] paid at [spentAt]. */
    private fun expense(id: String, spentAt: String) = FoodExpense(
        id = id,
        amountFcfa = 1500,
        spentAt = Instant.parse(spentAt),
        merchant = "my-merchant",
        kind = FoodExpenseKind.Restaurant,
        state = FoodExpenseState.Pending,
        mealId = null,
    )
}
