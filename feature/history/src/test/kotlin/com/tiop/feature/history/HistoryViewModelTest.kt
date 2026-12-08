package com.tiop.feature.history

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.meal.FakeLeftoverRepository
import com.tiop.core.data.meal.FakeMealLogger
import com.tiop.core.data.meal.FakeMealRepository
import com.tiop.core.data.meal.FakeWeekReview
import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.PortionSize
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class HistoryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val meals = FakeMealRepository()
    private val dishes = FakeDishRepository()
    private val leftovers = FakeLeftoverRepository()
    private val logger = FakeMealLogger()
    private lateinit var viewModel: HistoryViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        // 2026-12-08 is a Tuesday: the week starts on Monday the 7th.
        viewModel = HistoryViewModel(
            meals = meals,
            dishes = dishes,
            leftovers = leftovers,
            review = FakeWeekReview(),
            logger = logger,
            clock = Clock.fixed(Instant.parse("2026-12-08T18:00:00Z"), ZoneOffset.UTC),
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class UiState {
        @Test
        fun `should give the meals of the week by day, the latest first`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            meals.save(meal(id = "my-id-1", eatenAt = "2026-12-06T13:00:00Z"))
            meals.save(meal(id = "my-id-2", eatenAt = "2026-12-07T13:00:00Z"))
            meals.save(meal(id = "my-id-3", eatenAt = "2026-12-08T13:00:00Z"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value
            state.start shouldBe LocalDate.parse("2026-12-07")
            state.days.map { it.date } shouldContainExactly
                listOf(LocalDate.parse("2026-12-08"), LocalDate.parse("2026-12-07"))
            state.mealCount shouldBe 2
        }

        @Test
        fun `should show what is left of a dish on its last meal cooked at home only`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            leftovers.save(Leftover(dishId = "my-dish-id", portions = 1.0, goodUntil = LocalDate.parse("2026-12-09")))
            meals.save(meal(id = "my-id-1", eatenAt = "2026-12-07T13:00:00Z"))
            meals.save(meal(id = "my-id-2", eatenAt = "2026-12-08T13:00:00Z"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.days.flatMap { it.meals }.map { it.leftoverPortions } shouldContainExactly
                listOf(1.0, null)
        }
    }

    @Nested
    inner class OnPeriodSelected {
        @Test
        fun `should start the month on its first day`() = runTest(dispatcher) {
            // given
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onPeriodSelected(HistoryPeriod.Month)
            advanceUntilIdle()

            // then
            viewModel.uiState.value.start shouldBe LocalDate.parse("2026-12-01")
        }
    }

    @Nested
    inner class OnDelete {
        @Test
        fun `should delete the meal being edited and close its sheet`() = runTest(dispatcher) {
            // given
            val meal = meal(id = "my-id", eatenAt = "2026-12-08T13:00:00Z")
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onEdit(
                MealRow(meal = meal, date = LocalDate.parse("2026-12-08"), dishName = "Ndolé", leftoverPortions = null),
            )

            // when
            viewModel.onDelete()
            advanceUntilIdle()

            // then
            logger.deleted shouldContainExactly listOf(meal)
            viewModel.uiState.value.editing.shouldBeNull()
        }
    }

    @Nested
    inner class OnResize {
        @Test
        fun `should change the portion of the meal being edited`() = runTest(dispatcher) {
            // given
            val meal = meal(id = "my-id", eatenAt = "2026-12-08T13:00:00Z")
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onEdit(
                MealRow(meal = meal, date = LocalDate.parse("2026-12-08"), dishName = "Ndolé", leftoverPortions = null),
            )

            // when
            viewModel.onResize(PortionSize.Small)
            advanceUntilIdle()

            // then
            logger.resized shouldContainExactly listOf(meal to PortionSize.Small)
        }
    }

    /** Returns a meal of « my-dish-id » cooked at home, eaten at [eatenAt]. */
    private fun meal(id: String, eatenAt: String) = MealLog(
        id = id,
        dishId = "my-dish-id",
        eatenAt = Instant.parse(eatenAt),
        portions = 1.0,
        origin = MealOrigin.Cooked,
        cookedBy = null,
        placeId = null,
        priceFcfa = null,
        photoUri = null,
        healthRecordId = "my-health-record-id-$id",
        healthSentAt = null,
    )

    /** Returns a recipe of the dish [id] named [name], without lines. */
    private fun recipe(id: String, name: String) = Recipe(
        dish = Dish(
            id = id,
            name = name,
            servings = 4,
            prepMinutes = null,
            keepsDays = 1,
            tags = emptySet(),
            area = null,
            category = null,
            bought = false,
            photoUrl = null,
            videoUrl = null,
            userEdited = false,
            userRemoved = false,
        ),
        ingredients = emptyList(),
        steps = emptyList(),
        origins = emptyList(),
    )
}
