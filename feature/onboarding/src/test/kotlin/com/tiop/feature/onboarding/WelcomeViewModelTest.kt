package com.tiop.feature.onboarding

import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.nutrition.DailyNeedsImpl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@OptIn(ExperimentalCoroutinesApi::class)
internal class WelcomeViewModelTest {
    private val preferences = FakeUserPreferencesRepository()
    private val profiles = FakeNutritionProfileRepository()
    private val viewModel by lazy {
        WelcomeViewModel(
            preferences = preferences,
            profiles = profiles,
            needs = DailyNeedsImpl(),
            clock = Clock.fixed(Instant.parse("2026-12-09T08:00:00Z"), ZoneOffset.UTC),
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
    inner class OnLargeHouseholdEntered {
        @Test
        fun `should keep a household of three or more`() {
            // when
            val kept = viewModel.onLargeHouseholdEntered("4")

            // then
            kept.shouldBeTrue()
            viewModel.uiState.value.householdSize shouldBe 4
        }

        @ParameterizedTest
        @ValueSource(strings = ["", "2", "21", "abc"])
        fun `should refuse what is not a larger household`(text: String) {
            // when
            val kept = viewModel.onLargeHouseholdEntered(text)

            // then
            kept.shouldBeFalse()
            viewModel.uiState.value.householdSize shouldBe 1
        }
    }

    @Nested
    inner class OnStart {
        @Test
        fun `should save what the user filled in, then go on`() = runTest {
            // given
            viewModel.onFirstNameChange(" Krawist ")
            viewModel.onMealsPerDaySelected(2)
            viewModel.onHouseholdSizeSelected(2)
            var saved = false

            // when
            viewModel.onStart(onSaved = { saved = true })

            // then
            saved.shouldBeTrue()
            preferences.firstName.value shouldBe "Krawist"
            preferences.mealsPerDay.value shouldBe 2
            preferences.householdSize.value shouldBe 2
        }

        @Test
        fun `should not save an empty first name`() = runTest {
            // given
            viewModel.onFirstNameChange("  ")

            // when
            viewModel.onStart(onSaved = {})

            // then
            preferences.firstName.value.shouldBeNull()
        }
    }

    @Nested
    inner class OnNext {
        @Test
        fun `should go to the next step`() = runTest {
            // when
            viewModel.onNext()

            // then
            viewModel.uiState.value.step shouldBe WelcomeStep.Meals
        }

        @Test
        fun `should work out the energy of a sport day from the body`() = runTest {
            // given
            viewModel.onNext()
            viewModel.onNext()
            viewModel.onBodyChange(BodyField.Weight, "72")
            viewModel.onBodyChange(BodyField.Height, "172")
            viewModel.onBodyChange(BodyField.Age, "37")
            viewModel.onSexSelected(Sex.Male)

            // when
            viewModel.onNext()

            // then
            viewModel.uiState.value.step shouldBe WelcomeStep.Ready
            viewModel.uiState.value.energy.shouldNotBeNull()
        }

        @Test
        fun `should leave out the body the user skipped`() = runTest {
            // given
            viewModel.onNext()
            viewModel.onNext()
            viewModel.onBodyChange(BodyField.Weight, "72")

            // when
            viewModel.onNext(skip = true)

            // then
            viewModel.uiState.value.weight shouldBe ""
            viewModel.uiState.value.energy.shouldBeNull()
        }
    }

    @Nested
    inner class OnBack {
        @Test
        fun `should go back to the step before`() = runTest {
            // given
            viewModel.onNext()

            // when
            viewModel.onBack()

            // then
            viewModel.uiState.value.step shouldBe WelcomeStep.Name
        }
    }
}
