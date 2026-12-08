package com.tiop.feature.settings.health

import com.tiop.core.data.health.FakeMealSender
import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.data.nutrition.ProfileNeedsReader
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import com.tiop.core.engine.nutrition.DailyNeedsImpl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneOffset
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
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@OptIn(ExperimentalCoroutinesApi::class)
internal class HealthViewModelTest {
    private val profiles = FakeNutritionProfileRepository()

    // 2026-12-07 at noon in UTC, a Monday.
    private val clock = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneOffset.UTC)

    private val viewModel by lazy {
        HealthViewModel(
            profiles = profiles,
            needs = DailyNeedsImpl(),
            sender = FakeMealSender(),
            needsToday = ProfileNeedsReader(profiles = profiles, clock = clock),
            clock = clock,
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
    inner class UiState {
        @Test
        fun `should show no need while the profile is partial`() = runTest {
            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            val uiState = viewModel.uiState.value.shouldNotBeNull()
            uiState.zones.shouldBeEmpty()
            uiState.basis.shouldBeNull()
        }

        @Test
        fun `should mark the zones set by hand as adjusted under the custom goal`() = runTest {
            // given
            profiles.profile.value = profiles.profile.value.copy(goal = NutritionGoal.Custom)
            profiles.overrides.value = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.shouldNotBeNull().adjusted shouldContainExactlyInAnyOrder listOf(Nutrient.Fibre)
        }

        @Test
        fun `should mark no zone as adjusted under another goal`() = runTest {
            // given
            profiles.overrides.value = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            viewModel.uiState.value.shouldNotBeNull().adjusted.shouldBeEmpty()
        }

        @Test
        fun `should show today's needs once the profile is complete`() = runTest {
            // given
            profiles.profile.value = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

            // then
            val uiState = viewModel.uiState.value.shouldNotBeNull()
            uiState.zones.keys shouldContainExactlyInAnyOrder Nutrient.entries
            uiState.basis.shouldNotBeNull().sportDay.shouldBeTrue()
        }
    }

    @Nested
    inner class SaveWeight {
        @ParameterizedTest
        @CsvSource("'72', 72.0", "'72,5', 72.5", "' 80.4 ', 80.4")
        fun `should save a weight written with a comma or a point`(text: String, expected: Double) = runTest {
            // when
            val saved = viewModel.saveWeight(text)

            // then
            saved.shouldBeTrue()
            profiles.profile.value.weightKg shouldBe expected
        }

        @ParameterizedTest
        @ValueSource(strings = ["", "abc", "29", "301"])
        fun `should refuse a text that is not a possible weight`(text: String) = runTest {
            // when
            val saved = viewModel.saveWeight(text)

            // then
            saved.shouldBeFalse()
            profiles.profile.value.weightKg.shouldBeNull()
        }
    }

    @Nested
    inner class SaveHeight {
        @Test
        fun `should save the height in centimetres`() = runTest {
            // when
            val saved = viewModel.saveHeight("174")

            // then
            saved.shouldBeTrue()
            profiles.profile.value.heightCm shouldBe 174.0
        }

        @Test
        fun `should refuse a height in metres`() = runTest {
            // when
            val saved = viewModel.saveHeight("1,74")

            // then
            saved.shouldBeFalse()
            profiles.profile.value.heightCm.shouldBeNull()
        }
    }

    @Nested
    inner class SaveAge {
        @Test
        fun `should save the age in years`() = runTest {
            // when
            val saved = viewModel.saveAge("27")

            // then
            saved.shouldBeTrue()
            profiles.profile.value.ageYears shouldBe 27
        }

        @Test
        fun `should refuse an age below fifteen`() = runTest {
            // when
            val saved = viewModel.saveAge("12")

            // then
            saved.shouldBeFalse()
            profiles.profile.value.ageYears.shouldBeNull()
        }
    }

    @Nested
    inner class OnGoalSelected {
        @Test
        fun `should save the goal`() = runTest {
            // when
            viewModel.onGoalSelected(NutritionGoal.GainMuscle)

            // then
            profiles.profile.value.goal shouldBe NutritionGoal.GainMuscle
        }

        @Test
        fun `should keep the zones of the previous goal when choosing the custom one`() = runTest {
            // given
            profiles.profile.value = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.LoseFat,
                sendToHealthConnect = false,
            )

            // when
            viewModel.onGoalSelected(NutritionGoal.Custom)

            // then
            profiles.overrides.value.map { it.nutrient } shouldContainExactlyInAnyOrder listOf(
                Nutrient.Energy,
                Nutrient.Protein,
                Nutrient.Carbohydrates,
                Nutrient.Fat,
                Nutrient.AddedSugars,
            )
            val protein = profiles.overrides.value.first { it.nutrient == Nutrient.Protein }
            protein.min.shouldNotBeNull() shouldBe (129.6 plusOrMinus 0.001)
            protein.max.shouldNotBeNull() shouldBe (172.8 plusOrMinus 0.001)
        }

        @Test
        fun `should drop the old overrides when choosing the custom goal from the maintain one`() = runTest {
            // given
            profiles.overrides.value = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            viewModel.onGoalSelected(NutritionGoal.Custom)

            // then
            profiles.overrides.value.shouldBeEmpty()
        }

        @Test
        fun `should keep the overrides when leaving the custom goal`() = runTest {
            // given
            profiles.profile.value = profiles.profile.value.copy(goal = NutritionGoal.Custom)
            profiles.overrides.value = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            viewModel.onGoalSelected(NutritionGoal.Maintain)

            // then
            profiles.overrides.value shouldContainExactly listOf(
                NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null),
            )
        }
    }

    @Nested
    inner class SaveZone {
        @ParameterizedTest
        @CsvSource("'100', '150', 100.0, 150.0", "'100,5', '', 100.5, ", "'', '150', , 150.0")
        fun `should save a zone with one or both bounds`(minText: String, maxText: String, min: Double?, max: Double?) =
            runTest {
                // when
                val error = viewModel.saveZone(nutrient = Nutrient.Protein, minText = minText, maxText = maxText)

                // then
                error.shouldBeNull()
                profiles.overrides.value shouldContainExactly listOf(
                    NutrientZoneOverride(nutrient = Nutrient.Protein, min = min, max = max),
                )
            }

        @ParameterizedTest
        @CsvSource("'abc', '150', NotANumber", "'-5', '150', NotANumber", "'', '', Empty", "'160', '150', MinAboveMax")
        fun `should refuse a zone that cannot be used`(minText: String, maxText: String, expected: ZoneError) =
            runTest {
                // when
                val error = viewModel.saveZone(nutrient = Nutrient.Protein, minText = minText, maxText = maxText)

                // then
                error shouldBe expected
                profiles.overrides.value.shouldBeEmpty()
            }
    }

    @Nested
    inner class ResetZone {
        @Test
        fun `should give the nutrient back its computed zone`() = runTest {
            // given
            profiles.overrides.value = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            viewModel.resetZone(Nutrient.Fibre)

            // then
            profiles.overrides.value.shouldBeEmpty()
        }
    }

    @Nested
    inner class OnSexSelected {
        @Test
        fun `should save the sex and keep the rest of the profile`() = runTest {
            // given
            profiles.profile.value = profiles.profile.value.copy(weightKg = 72.0)

            // when
            viewModel.onSexSelected(Sex.Female)

            // then
            profiles.profile.value shouldBeEqualToComparingFields NutritionProfile(
                weightKg = 72.0,
                heightCm = null,
                ageYears = null,
                sex = Sex.Female,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )
        }
    }

    @Nested
    inner class OnSportDaysSelected {
        @Test
        fun `should save the sport days`() = runTest {
            // when
            viewModel.onSportDaysSelected(setOf(DayOfWeek.MONDAY, DayOfWeek.SATURDAY))

            // then
            profiles.profile.value.sportDays shouldContainExactlyInAnyOrder listOf(DayOfWeek.MONDAY, DayOfWeek.SATURDAY)
        }
    }

    @Nested
    inner class OnSendToHealthConnectChanged {
        @Test
        fun `should turn the sending on`() = runTest {
            // when
            viewModel.onSendToHealthConnectChanged(true)

            // then
            profiles.profile.value.sendToHealthConnect.shouldBeTrue()
        }
    }
}
