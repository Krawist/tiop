package com.tiop.feature.nutrition.day

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.nutrition.DayReport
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
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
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
internal class DaySummaryViewModelTest {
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

    @Nested
    inner class UiState {
        @Test
        fun `should show the day with Tiop's advice`() = runTest(dispatcher) {
            // given
            reader.dayReport.value = DayReport(
                meals = emptyList(),
                goal = NutritionGoal.Maintain,
                sportDay = false,
                nutrition = PortionNutrition(
                    amounts = mapOf(Nutrient.Protein to 40.0),
                    zones = mapOf(Nutrient.Protein to NutrientZone(min = 80.0, max = 150.0)),
                    statuses = mapOf(Nutrient.Protein to NutrientStatus.NotEnough),
                ),
                sentAt = null,
            )
            val viewModel = DaySummaryViewModel(
                savedStateHandle = SavedStateHandle(mapOf("date" to "2026-12-08")),
                reader = reader,
                adviser = NutritionAdviserImpl(),
                details = details,
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value.shouldNotBeNull()
            state.date.toString() shouldBe "2026-12-08"
            state.advice shouldBe NutritionAdvice.MissingEssential(Nutrient.Protein)
        }
    }

    @Nested
    inner class NutrientSheet {
        @Test
        fun `should open the sheet of the nutrient asked when the day opens`() = runTest(dispatcher) {
            // given
            details.nutrientDetails.value = NutrientDetails(
                basis = null,
                goal = NutritionGoal.Maintain,
                zone = null,
                adjusted = false,
                sources = emptyList(),
            )
            val viewModel = DaySummaryViewModel(
                savedStateHandle = SavedStateHandle(mapOf("date" to "2026-12-08", "nutrient" to "Iron")),
                reader = reader,
                adviser = NutritionAdviserImpl(),
                details = details,
            )
            backgroundScope.launch { viewModel.nutrientSheet.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.nutrientSheet.value.shouldNotBeNull().nutrient shouldBe Nutrient.Iron
        }
    }
}
