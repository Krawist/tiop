package com.tiop.core.data.cauri

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseKind
import com.tiop.core.engine.expense.FoodExpenseState
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class FoodExpenseRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: FoodExpenseRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = FoodExpenseRepositoryImpl(database.foodExpenseDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class SaveNew {
        @Test
        fun `should keep what the user answered when the same expense comes again`() = runTest {
            // given
            val expense = FoodExpense(
                id = "my-id",
                amountFcfa = 1500,
                spentAt = Instant.parse("2026-12-08T12:00:00Z"),
                merchant = "my-merchant",
                kind = FoodExpenseKind.Restaurant,
                state = FoodExpenseState.Pending,
                mealId = null,
            )
            repository.saveNew(listOf(expense))
            repository.dismiss("my-id")

            // when
            repository.saveNew(listOf(expense))

            // then
            repository.expenses.first().single() shouldBeEqualToComparingFields
                expense.copy(state = FoodExpenseState.Dismissed)
        }
    }

    @Nested
    inner class Latest {
        @Test
        fun `should give when the latest expense was paid`() = runTest {
            // given
            repository.saveNew(
                listOf("2026-12-07T12:00:00Z", "2026-12-08T12:00:00Z").mapIndexed { index, time ->
                    FoodExpense(
                        id = "my-id-${index + 1}",
                        amountFcfa = 1500,
                        spentAt = Instant.parse(time),
                        merchant = null,
                        kind = FoodExpenseKind.Groceries,
                        state = FoodExpenseState.Pending,
                        mealId = null,
                    )
                },
            )

            // when
            val latest = repository.latest()

            // then
            latest.shouldNotBeNull() shouldBe Instant.parse("2026-12-08T12:00:00Z")
        }
    }
}
