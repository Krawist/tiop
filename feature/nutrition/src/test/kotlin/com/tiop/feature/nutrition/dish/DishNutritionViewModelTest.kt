package com.tiop.feature.nutrition.dish

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.nutrition.DishReport
import com.tiop.core.data.nutrition.FakeNutrientDetailsReader
import com.tiop.core.data.nutrition.FakeNutritionReader
import com.tiop.core.data.nutrition.NutrientDetails
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.NutritionAdvice
import com.tiop.core.engine.nutrition.NutritionAdviserImpl
import com.tiop.core.engine.nutrition.PortionNutrition
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.time.Clock
import java.time.Instant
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
internal class DishNutritionViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val reader = FakeNutritionReader()
    private val details = FakeNutrientDetailsReader()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /** Creates the view model for the dish « my-dish-id » shown first at [portions]. */
    private fun viewModelAt(portions: Double) = DishNutritionViewModel(
        savedStateHandle = SavedStateHandle(mapOf("dishId" to "my-dish-id", "portions" to portions)),
        reader = reader,
        adviser = NutritionAdviserImpl(),
        details = details,
        clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class UiState {
        @Test
        fun `should show the report with Tiop's advice`() = runTest(dispatcher) {
            // given
            reader.dishReport.value = DishReport(
                name = "my-name",
                goal = NutritionGoal.Maintain,
                sportDay = false,
                nutrition = PortionNutrition(
                    amounts = mapOf(Nutrient.Salt to 6.0),
                    zones = mapOf(Nutrient.Salt to NutrientZone(min = null, max = 5.0)),
                    statuses = mapOf(Nutrient.Salt to NutrientStatus.Excess),
                ),
                known = true,
            )
            val viewModel = viewModelAt(portions = 1.0)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value.shouldBeInstanceOf<DishNutritionUiState.Shown>()
            state.advice shouldBe NutritionAdvice.Excess(Nutrient.Salt)
        }

        @Test
        fun `should say the dish is missing when the reader has none`() = runTest(dispatcher) {
            // given
            val viewModel = viewModelAt(portions = 1.0)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value shouldBe DishNutritionUiState.Missing
        }

        @Test
        fun `should ask the reader for the portions of the meal`() = runTest(dispatcher) {
            // given
            val viewModel = viewModelAt(portions = 1.5)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            reader.askedPortions.shouldNotBeNull() shouldBe 1.5
        }
    }

    @Nested
    inner class OnMorePortions {
        @Test
        fun `should show the next step of portions`() = runTest(dispatcher) {
            // given
            val viewModel = viewModelAt(portions = 1.0)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onMorePortions()
            advanceUntilIdle()

            // then
            reader.askedPortions.shouldNotBeNull() shouldBe 1.25
        }

        @Test
        fun `should stay at three portions`() = runTest(dispatcher) {
            // given
            val viewModel = viewModelAt(portions = 3.0)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onMorePortions()
            advanceUntilIdle()

            // then
            reader.askedPortions.shouldNotBeNull() shouldBe 3.0
        }
    }

    @Nested
    inner class OnFewerPortions {
        @Test
        fun `should go to the step below a portion not on the steps`() = runTest(dispatcher) {
            // given
            val viewModel = viewModelAt(portions = 1.1)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onFewerPortions()
            advanceUntilIdle()

            // then
            reader.askedPortions.shouldNotBeNull() shouldBe 1.0
        }
    }

    @Nested
    inner class OnOpenNutrient {
        @Test
        fun `should open the sheet of the nutrient touched`() = runTest(dispatcher) {
            // given
            details.nutrientDetails.value = NutrientDetails(
                basis = null,
                goal = NutritionGoal.Maintain,
                zone = null,
                adjusted = false,
                sources = emptyList(),
            )
            val viewModel = viewModelAt(portions = 1.0)
            backgroundScope.launch { viewModel.nutrientSheet.collect() }

            // when
            viewModel.onOpenNutrient(Nutrient.Iron)
            advanceUntilIdle()

            // then
            viewModel.nutrientSheet.value.shouldNotBeNull().nutrient shouldBe Nutrient.Iron
        }

        @Test
        fun `should close the sheet`() = runTest(dispatcher) {
            // given
            details.nutrientDetails.value = NutrientDetails(
                basis = null,
                goal = NutritionGoal.Maintain,
                zone = null,
                adjusted = false,
                sources = emptyList(),
            )
            val viewModel = viewModelAt(portions = 1.0)
            backgroundScope.launch { viewModel.nutrientSheet.collect() }
            viewModel.onOpenNutrient(Nutrient.Iron)
            advanceUntilIdle()

            // when
            viewModel.onOpenNutrient(null)
            advanceUntilIdle()

            // then
            viewModel.nutrientSheet.value.shouldBeNull()
        }
    }
}
