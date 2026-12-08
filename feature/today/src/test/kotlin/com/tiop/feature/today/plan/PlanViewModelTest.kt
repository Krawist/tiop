package com.tiop.feature.today.plan

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.meal.FakeSuggester
import com.tiop.core.data.plan.WeekPlanReader
import com.tiop.core.data.share.MenuReader
import com.tiop.core.engine.plan.PlanChoice
import com.tiop.core.engine.plan.PlanKind
import com.tiop.core.engine.plan.PlannedDay
import com.tiop.core.engine.share.Menu
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class PlanViewModelTest {
    private val days = MutableStateFlow<List<PlannedDay>>(emptyList())
    private val chosen = mutableListOf<Pair<LocalDate, PlanChoice?>>()
    private val viewModel by lazy {
        PlanViewModel(
            plan = object : WeekPlanReader {
                override fun plan(today: LocalDate): Flow<List<PlannedDay>> = days

                override suspend fun choose(date: LocalDate, choice: PlanChoice?) {
                    chosen += date to choice
                }
            },
            suggester = FakeSuggester(),
            dishes = FakeDishRepository(),
            menus = object : MenuReader {
                override suspend fun menuOf(dishId: String, days: Int): Menu? = null
            },
            clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
        )
    }

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class UiState {
        @Test
        fun `should tell when Saturday is cooked for Sunday`() = runTest {
            // given
            days.value = listOf(
                PlannedDay(
                    date = LocalDate.parse("2026-12-12"),
                    kind = PlanKind.Cook,
                    dishId = "my-dish-id",
                    days = 2,
                    minutes = null,
                    buy = null,
                    chosen = false,
                ),
            )
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.shouldNotBeNull().saturdayCoversSunday.shouldBeTrue()
        }
    }

    @Nested
    inner class OnChoose {
        @Test
        fun `should keep that someone cooks on the day chosen`() = runTest {
            // given
            viewModel.onChoosing(LocalDate.parse("2026-12-09"))

            // when
            viewModel.onChoose(PlanChoice(kind = PlanKind.SomeoneCooks, dishId = null))

            // then
            chosen shouldContainExactly listOf(
                LocalDate.parse("2026-12-09") to PlanChoice(kind = PlanKind.SomeoneCooks, dishId = null),
            )
        }
    }
}
