package com.tiop.feature.settings

import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.model.TiopStyle
import io.kotest.matchers.shouldBe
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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

@OptIn(ExperimentalCoroutinesApi::class)
internal class SettingsViewModelTest {
    private val preferences = FakeUserPreferencesRepository()
    private val profiles = FakeNutritionProfileRepository()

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
        @ParameterizedTest
        @EnumSource(TiopStyle::class)
        fun `should show the saved style`(style: TiopStyle) = runTest {
            // given
            preferences.style.value = style
            val viewModel = SettingsViewModel(preferences = preferences, profiles = profiles)

            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.style shouldBe style
        }
    }

    @Nested
    inner class OnStyleSelected {
        @Test
        fun `should save the chosen style`() = runTest {
            // given
            val viewModel = SettingsViewModel(preferences = preferences, profiles = profiles)

            // when
            viewModel.onStyleSelected(TiopStyle.Glass)

            // then
            preferences.style.value shouldBe TiopStyle.Glass
        }
    }
}
