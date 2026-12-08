package com.tiop.feature.settings.reminders

import com.tiop.core.data.preferences.FakeReminderSettingsRepository
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.time.LocalTime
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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@OptIn(ExperimentalCoroutinesApi::class)
internal class RemindersViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val settings = FakeReminderSettingsRepository()
    private lateinit var viewModel: RemindersViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = RemindersViewModel(settings)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class SaveMorning {
        @ParameterizedTest
        @ValueSource(strings = ["7:45", "07h45", "7 h 45", "7.45"])
        fun `should read the time as people write it`(text: String) = runTest(dispatcher) {
            // when
            val saved = viewModel.saveMorning(text)
            advanceUntilIdle()

            // then
            saved.shouldBeTrue()
            settings.morningTime.value.toString() shouldBe "07:45"
        }

        @Test
        fun `should read a whole hour`() = runTest(dispatcher) {
            // when
            viewModel.saveMorning("8h")
            advanceUntilIdle()

            // then
            settings.morningTime.value.toString() shouldBe "08:00"
        }

        @ParameterizedTest
        @ValueSource(strings = ["", "25:00", "7:75", "bientôt"])
        fun `should refuse what is not a time`(text: String) = runTest(dispatcher) {
            // when
            val saved = viewModel.saveMorning(text)

            // then
            saved.shouldBeFalse()
        }
    }

    @Nested
    inner class SaveMeal {
        @Test
        fun `should let Tiop learn the time again when empty`() = runTest(dispatcher) {
            // given
            settings.mealTime.value = LocalTime.of(12, 0)

            // when
            val saved = viewModel.saveMeal("")
            advanceUntilIdle()

            // then
            saved.shouldBeTrue()
            settings.mealTime.value.shouldBeNull()
        }
    }
}
