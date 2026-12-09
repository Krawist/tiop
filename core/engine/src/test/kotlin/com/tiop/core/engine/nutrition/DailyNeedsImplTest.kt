package com.tiop.core.engine.nutrition

import com.tiop.core.engine.activity.DayActivity
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.EnumSource

// The fixture of the mockups is a man of 72 kg, 172 cm and 37 years, who does sport on Mondays: his resting energy is
// 1 615 kcal, so 2 503 kcal on a sport day and 2 261 kcal on a rest day.
internal class DailyNeedsImplTest {
    private val needs = DailyNeedsImpl()

    // 2026-12-07 is a Monday, 2026-12-08 a Tuesday.
    private val monday = LocalDate.of(2026, 12, 7)
    private val tuesday = LocalDate.of(2026, 12, 8)

    @Nested
    inner class TargetEnergy {
        @ParameterizedTest
        @CsvSource("Maintain, 2503.25", "LoseFat, 2127.7625", "GainMuscle, 2753.575", "Custom, 2503.25")
        fun `should aim at the energy of the goal`(goal: NutritionGoal, expected: Double) {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = goal,
                sendToHealthConnect = false,
            )

            // when
            val energy = needs.targetEnergy(profile = profile, date = monday, activity = null)

            // then
            energy.shouldNotBeNull() shouldBe (expected plusOrMinus 0.001)
        }

        @Test
        fun `should aim lower on a rest day`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val energy = needs.targetEnergy(profile = profile, date = tuesday, activity = null)

            // then
            energy.shouldNotBeNull() shouldBe (2261.0 plusOrMinus 0.001)
        }

        @Test
        fun `should use the formula for women`() {
            // given
            val profile = NutritionProfile(
                weightKg = 60.0,
                heightCm = 165.0,
                ageYears = 30,
                sex = Sex.Female,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val energy = needs.targetEnergy(profile = profile, date = monday, activity = null)

            // then
            energy.shouldNotBeNull() shouldBe (1848.35 plusOrMinus 0.001)
        }

        @Test
        fun `should not aim at any energy while the profile is partial`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = null,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val energy = needs.targetEnergy(profile = profile, date = monday, activity = null)

            // then
            energy.shouldBeNull()
        }
    }

    @Nested
    inner class Basis {
        @Test
        fun `should give the figures the needs of a sport day are computed from`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.LoseFat,
                sendToHealthConnect = false,
            )

            // when
            val basis = needs.basis(profile = profile, date = monday, activity = null)

            // then
            basis.shouldNotBeNull() shouldBeEqualToComparingFields NeedBasis(
                restingEnergy = 1615.0,
                sportDay = true,
                activityFactor = 1.55,
                activeCalories = null,
                maintenanceEnergy = 2503.25,
                targetEnergy = 2127.7625,
                weightKg = 72.0,
                proteinPerKgMin = 1.8,
                proteinPerKgMax = 2.4,
            )
        }

        @Test
        fun `should give no figures while the profile is partial`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = null,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val basis = needs.basis(profile = profile, date = monday, activity = null)

            // then
            basis.shouldBeNull()
        }
    }

    @Nested
    inner class Zones {
        @Test
        fun `should give the zones of the mockups on a sport day under the maintain goal`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            val energy = zones.getValue(Nutrient.Energy)
            energy.min.shouldNotBeNull() shouldBe (2250.0 plusOrMinus 5.0)
            energy.max.shouldNotBeNull() shouldBe (2750.0 plusOrMinus 5.0)
            val protein = zones.getValue(Nutrient.Protein)
            protein.min.shouldNotBeNull() shouldBe (86.4 plusOrMinus 0.001)
            protein.max.shouldNotBeNull() shouldBe (158.4 plusOrMinus 0.001)
        }

        @Test
        fun `should give a zone to every nutrient once the profile is complete`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            zones.keys shouldContainExactlyInAnyOrder Nutrient.entries
        }

        @ParameterizedTest
        @CsvSource(
            "Maintain, 2252.925, 2753.575",
            "LoseFat, 1914.98625, 2340.53875",
            "GainMuscle, 2478.2175, 3028.9325",
        )
        fun `should move the energy zone with the goal`(goal: NutritionGoal, min: Double, max: Double) {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = goal,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            val energy = zones.getValue(Nutrient.Energy)
            energy.min.shouldNotBeNull() shouldBe (min plusOrMinus 0.001)
            energy.max.shouldNotBeNull() shouldBe (max plusOrMinus 0.001)
        }

        @Test
        fun `should lower the energy zone on a rest day`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = tuesday, activity = null, overrides = emptyList())

            // then
            val energy = zones.getValue(Nutrient.Energy)
            energy.min.shouldNotBeNull() shouldBe (2034.9 plusOrMinus 0.001)
            energy.max.shouldNotBeNull() shouldBe (2487.1 plusOrMinus 0.001)
        }

        @ParameterizedTest
        @CsvSource("Maintain, 86.4, 158.4", "LoseFat, 129.6, 172.8", "GainMuscle, 115.2, 158.4")
        fun `should set the protein zone per kilo for the goal`(goal: NutritionGoal, min: Double, max: Double) {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = goal,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            val protein = zones.getValue(Nutrient.Protein)
            protein.min.shouldNotBeNull() shouldBe (min plusOrMinus 0.001)
            protein.max.shouldNotBeNull() shouldBe (max plusOrMinus 0.001)
        }

        @ParameterizedTest
        @CsvSource(
            "Carbohydrates, 281.615625, 375.4875",
            "Fat, 55.627778, 97.348611",
        )
        fun `should convert the share of energy into grams`(nutrient: Nutrient, min: Double, max: Double) {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            val zone = zones.getValue(nutrient)
            zone.min.shouldNotBeNull() shouldBe (min plusOrMinus 0.001)
            zone.max.shouldNotBeNull() shouldBe (max plusOrMinus 0.001)
        }

        @Test
        fun `should limit added sugars to a tenth of the energy, from zero`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            val sugars = zones.getValue(Nutrient.AddedSugars)
            sugars.min.shouldBeNull()
            sugars.max.shouldNotBeNull() shouldBe (62.58125 plusOrMinus 0.001)
        }

        @ParameterizedTest
        @CsvSource(
            "Fibre, 25, 70",
            "Salt, , 5",
            "Iron, 8, 45",
            "Calcium, 1000, 2500",
            "VitaminC, 90, 2000",
            "Potassium, 3400, ",
        )
        fun `should give the fixed zones of a man`(nutrient: Nutrient, min: Double?, max: Double?) {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            zones.getValue(nutrient) shouldBeEqualToComparingFields NutrientZone(min = min, max = max)
        }

        @ParameterizedTest
        @CsvSource(
            "30, Iron, 18, 45",
            "55, Iron, 8, 45",
            "30, Calcium, 1000, 2500",
            "55, Calcium, 1200, 2000",
            "30, VitaminC, 75, 2000",
            "30, Potassium, 2600, ",
        )
        fun `should give the reference zones of a woman for her age`(
            age: Int,
            nutrient: Nutrient,
            min: Double?,
            max: Double?,
        ) {
            // given
            val profile = NutritionProfile(
                weightKg = 60.0,
                heightCm = 165.0,
                ageYears = age,
                sex = Sex.Female,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            zones.getValue(nutrient) shouldBeEqualToComparingFields NutrientZone(min = min, max = max)
        }

        @Test
        fun `should raise the calcium of a man from 71 years`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 71,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            zones.getValue(Nutrient.Calcium) shouldBeEqualToComparingFields NutrientZone(min = 1200.0, max = 2000.0)
        }

        @Test
        fun `should give no zone while the profile is partial`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = null,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            zones.shouldBeEmpty()
        }

        @Test
        fun `should replace the zone of an overridden nutrient only under the custom goal`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Custom,
                sendToHealthConnect = false,
            )
            val overrides = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = overrides)

            // then
            zones.getValue(Nutrient.Fibre) shouldBeEqualToComparingFields NutrientZone(min = 30.0, max = null)
        }

        @Test
        fun `should keep the maintain zones of the nutrients without override under the custom goal`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Custom,
                sendToHealthConnect = false,
            )
            val overrides = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = overrides)

            // then
            val protein = zones.getValue(Nutrient.Protein)
            protein.min.shouldNotBeNull() shouldBe (86.4 plusOrMinus 0.001)
            protein.max.shouldNotBeNull() shouldBe (158.4 plusOrMinus 0.001)
        }

        @ParameterizedTest
        @EnumSource(NutritionGoal::class, names = ["Custom"], mode = EnumSource.Mode.EXCLUDE)
        fun `should ignore the overrides under another goal`(goal: NutritionGoal) {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = goal,
                sendToHealthConnect = false,
            )
            val overrides = listOf(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = null))

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = overrides)

            // then
            zones.getValue(Nutrient.Fibre) shouldBeEqualToComparingFields NutrientZone(min = 25.0, max = 70.0)
        }

        @Test
        fun `should keep the overrides of a partial profile under the custom goal`() {
            // given
            val profile = NutritionProfile(
                weightKg = null,
                heightCm = null,
                ageYears = null,
                sex = null,
                sportDays = emptySet(),
                goal = NutritionGoal.Custom,
                sendToHealthConnect = false,
            )
            val overrides = listOf(NutrientZoneOverride(nutrient = Nutrient.Salt, min = null, max = 4.0))

            // when
            val zones = needs.zones(profile = profile, date = monday, activity = null, overrides = overrides)

            // then
            zones.keys shouldContainExactlyInAnyOrder listOf(Nutrient.Salt)
        }
    }

    @Nested
    inner class NeedsOf {
        @Test
        fun `should estimate the needs of a reference adult for a profile without figures`() {
            // given
            val profile = NutritionProfile(
                weightKg = null,
                heightCm = null,
                ageYears = null,
                sex = null,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val needs = needs.needsOf(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            needs.estimated.shouldBeTrue()
            needs.zones[Nutrient.Energy].shouldNotBeNull()
            needs.basis.shouldBeNull()
        }

        @Test
        fun `should not estimate the needs of a complete profile`() {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 172.0,
                ageYears = 37,
                sex = Sex.Male,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )

            // when
            val needs = needs.needsOf(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            needs.estimated.shouldBeFalse()
        }
    }

    @Nested
    inner class WithActivity {
        @Test
        fun `should add the active calories read to daily life`() {
            // given
            val profile = profile()
            val activity = DayActivity(date = tuesday, activeCalories = 600.0, sessionEnds = emptyList(), steps = 4_000)

            // when
            val energy = needs.targetEnergy(profile = profile, date = tuesday, activity = activity)

            // then
            // 1 615 kcal at rest × 1.2 for daily life, plus 600 kcal of activity.
            energy.shouldNotBeNull() shouldBe (2538.0 plusOrMinus 0.001)
        }

        @Test
        fun `should count a day with a session but no calories as a sport day`() {
            // given
            val profile = profile()
            val activity = DayActivity(
                date = tuesday,
                activeCalories = null,
                sessionEnds = listOf(Instant.parse("2026-12-08T17:00:00Z")),
                steps = null,
            )

            // when
            val energy = needs.targetEnergy(profile = profile, date = tuesday, activity = activity)

            // then
            energy.shouldNotBeNull() shouldBe (2503.25 plusOrMinus 0.001)
        }

        @Test
        fun `should keep the usual sport days when only the steps are read`() {
            // given
            val profile = profile()
            val activity = DayActivity(date = monday, activeCalories = null, sessionEnds = null, steps = 12_000)

            // when
            val energy = needs.targetEnergy(profile = profile, date = monday, activity = activity)

            // then
            energy.shouldNotBeNull() shouldBe (2503.25 plusOrMinus 0.001)
        }

        @Test
        fun `should count a usual sport day without a session read as a rest day`() {
            // given
            val profile = profile()
            val activity = DayActivity(date = monday, activeCalories = null, sessionEnds = emptyList(), steps = null)

            // when
            val energy = needs.targetEnergy(profile = profile, date = monday, activity = activity)

            // then
            energy.shouldNotBeNull() shouldBe (2261.0 plusOrMinus 0.001)
        }

        @Test
        fun `should keep the usual sport days when nothing is read`() {
            // given
            val profile = profile()

            // when
            val needs = needs.needsOf(profile = profile, date = monday, activity = null, overrides = emptyList())

            // then
            needs.sportDay.shouldBeTrue()
        }

        /** Returns the man of the mockups, who does sport on Mondays, at maintenance. */
        private fun profile() = NutritionProfile(
            weightKg = 72.0,
            heightCm = 172.0,
            ageYears = 37,
            sex = Sex.Male,
            sportDays = setOf(DayOfWeek.MONDAY),
            goal = NutritionGoal.Maintain,
            sendToHealthConnect = false,
        )
    }
}
