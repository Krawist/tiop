package com.tiop.feature.onboarding

import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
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
    private val viewModel by lazy { WelcomeViewModel(preferences) }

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
}
