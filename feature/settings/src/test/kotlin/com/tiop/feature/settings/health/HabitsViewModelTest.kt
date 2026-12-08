package com.tiop.feature.settings.health

import com.tiop.core.data.activity.FakeActivityReader
import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.engine.model.SportTiming
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.DayOfWeek
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
internal class HabitsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val profiles = FakeNutritionProfileRepository()
    private val activity = FakeActivityReader()
    private lateinit var viewModel: HabitsViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = HabitsViewModel(profiles = profiles, activity = activity)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class SaveMealWindow {
        @Test
        fun `should keep the time of the meal`() = runTest(dispatcher) {
            // when
            val saved = viewModel.saveMealWindow("14:00 - 17:00")
            advanceUntilIdle()

            // then
            saved.shouldBeTrue()
            profiles.profile.value.mealFrom.shouldNotBeNull().toString() shouldBe "14:00"
            profiles.profile.value.mealTo.shouldNotBeNull().toString() shouldBe "17:00"
        }

        @Test
        fun `should refuse one time alone`() = runTest(dispatcher) {
            // when
            val saved = viewModel.saveMealWindow("14:00")

            // then
            saved.shouldBeFalse()
        }
    }

    @Nested
    inner class OnSportTimingSelected {
        @Test
        fun `should keep that the user eats before the sport`() = runTest(dispatcher) {
            // when
            viewModel.onSportTimingSelected(SportTiming.BeforeSport)
            advanceUntilIdle()

            // then
            profiles.profile.value.sportTiming shouldBe SportTiming.BeforeSport
        }
    }

    @Nested
    inner class OnUseSeenSportDays {
        @Test
        fun `should take the days of the sessions as the usual sport days`() = runTest(dispatcher) {
            // given
            activity.seenSportDays.value = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)

            // when
            viewModel.onUseSeenSportDays()
            advanceUntilIdle()

            // then
            profiles.profile.value.sportDays shouldContainExactlyInAnyOrder setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
        }
    }
}
