package com.tiop

import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.model.TiopStyle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
internal class MainViewModelTest {
    private val preferences = FakeUserPreferencesRepository()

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
        fun `should be ready with the onboarding and the style once read`() = runTest {
            // given
            preferences.onboardingCompleted.value = true
            preferences.style.value = TiopStyle.Glass
            val viewModel = MainViewModel(preferences)

            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.shouldBeEqualToComparingFields(
                MainUiState.Ready(onboardingCompleted = true, style = TiopStyle.Glass),
            )
        }

        @Test
        fun `should follow a new style at once`() = runTest {
            // given
            val viewModel = MainViewModel(preferences)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // when
            preferences.style.value = TiopStyle.Glass

            // then
            viewModel.uiState.value.shouldBeEqualToComparingFields(
                MainUiState.Ready(onboardingCompleted = false, style = TiopStyle.Glass),
            )
        }
    }

    @Nested
    inner class OnOnboardingCompleted {
        @Test
        fun `should remember that the onboarding is done`() = runTest {
            // given
            val viewModel = MainViewModel(preferences)

            // when
            viewModel.onOnboardingCompleted()

            // then
            preferences.onboardingCompleted.value.shouldBeTrue()
        }
    }
}
