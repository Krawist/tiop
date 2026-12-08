package com.tiop.feature.recipes.cooking

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.pantry.FakePantryRepository
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishStep
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.normalize.LineScalerImpl
import com.tiop.core.engine.normalize.StepIngredientsImpl
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class CookingViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val dishes = FakeDishRepository()
    private val pantry = FakePantryRepository()
    private val alarm = FakeCookingTimerAlarm()
    private val clock = MovableClock(Instant.parse("2026-12-08T12:00:00Z"))
    private lateinit var viewModel: CookingViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = CookingViewModel(
            savedStateHandle = SavedStateHandle(mapOf("dishId" to "my-dish-id", "lineFactor" to 0.5)),
            dishes = dishes,
            cookingLines = CookingLines(scaler = LineScalerImpl(), stepIngredients = StepIngredientsImpl()),
            pantry = pantry,
            alarm = alarm,
            clock = clock,
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class OnLeave {
        @Test
        fun `should take what the dish used out of the fridge once cooked`() = runTest(dispatcher) {
            // when
            viewModel.onLeave(cooked = true)
            runCurrent()

            // then
            pantry.usedUp shouldContainExactly listOf("my-dish-id")
        }
    }

    @Nested
    inner class UiState {
        @Test
        fun `should show the first step with its ingredients for the quantities of the recipe page`() =
            runTest(dispatcher) {
                // given
                dishes.saveRecipe(recipe())
                backgroundScope.launch { viewModel.uiState.collect() }

                // when
                runCurrent()

                // then
                val step = viewModel.uiState.value.shouldBeInstanceOf<CookingUiState.Step>()
                step.step shouldBe 0
                step.ingredients shouldContainExactly listOf("1 can tuna")
                step.timer.shouldNotBeNull() shouldBeEqualToComparingFields
                    TimerUi(totalSeconds = 120, remainingSeconds = 120, running = false, started = false)
            }
    }

    @Nested
    inner class OnStartTimer {
        @Test
        fun `should ring the alarm at the end of the step's duration`() = runTest(dispatcher) {
            // given
            startCooking()

            // when
            viewModel.onStartTimer()
            runCurrent()

            // then
            alarm.scheduledAt shouldBe Instant.parse("2026-12-08T12:02:00Z")
        }

        @Test
        fun `should count down as the time passes`() = runTest(dispatcher) {
            // given
            startCooking()
            viewModel.onStartTimer()
            runCurrent()

            // when
            clock.now = Instant.parse("2026-12-08T12:00:36Z")
            advanceTimeBy(1_001)

            // then
            viewModel.uiState.value.shouldBeInstanceOf<CookingUiState.Step>().timer.shouldNotBeNull()
                .remainingSeconds shouldBe 84
        }
    }

    @Nested
    inner class OnPauseTimer {
        @Test
        fun `should keep the seconds left and cancel the alarm`() = runTest(dispatcher) {
            // given
            startCooking()
            viewModel.onStartTimer()
            runCurrent()
            clock.now = Instant.parse("2026-12-08T12:00:30Z")

            // when
            viewModel.onPauseTimer()
            advanceTimeBy(1_001)

            // then
            val timer = viewModel.uiState.value.shouldBeInstanceOf<CookingUiState.Step>().timer.shouldNotBeNull()
            timer.remainingSeconds shouldBe 90
            timer.running shouldBe false
            alarm.scheduledAt.shouldBeNull()
        }
    }

    @Nested
    inner class OnNext {
        @Test
        fun `should show the next step and stop the timer of the step left`() = runTest(dispatcher) {
            // given
            startCooking()
            viewModel.onStartTimer()
            runCurrent()

            // when
            viewModel.onNext()
            runCurrent()

            // then
            val step = viewModel.uiState.value.shouldBeInstanceOf<CookingUiState.Step>()
            step.step shouldBe 1
            step.timer.shouldBeNull()
            alarm.scheduledAt.shouldBeNull()
        }
    }

    @Nested
    inner class OnScreenHidden {
        @Test
        fun `should count down in a notification while the timer runs`() = runTest(dispatcher) {
            // given
            startCooking()
            viewModel.onStartTimer()
            runCurrent()

            // when
            viewModel.onScreenHidden()

            // then
            alarm.countdownTo shouldBe Instant.parse("2026-12-08T12:02:00Z")
        }
    }

    /** Saves the recipe and shows its first step. */
    private fun TestScope.startCooking() {
        backgroundScope.launch { dishes.saveRecipe(recipe()) }
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()
    }

    /** Returns a recipe of two steps: the tuna for two minutes, then serving. */
    private fun recipe() = Recipe(
        dish = Dish(
            id = "my-dish-id",
            name = "my-name",
            servings = 2,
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
        ingredients = listOf(
            DishIngredient(ingredientId = null, gramsPerPortion = null, preparation = null, text = "200 g spaghetti"),
            DishIngredient(ingredientId = null, gramsPerPortion = null, preparation = null, text = "2 cans tuna"),
        ),
        steps = listOf(
            DishStep(text = "Add the tuna and stir for 2 minutes.", durationSeconds = 120),
            DishStep(text = "Serve hot.", durationSeconds = null),
        ),
        origins = emptyList(),
    )
}
