package com.tiop.core.data.nutrition

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import java.time.DayOfWeek
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class NutritionProfileRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: NutritionProfileRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = NutritionProfileRepositoryImpl(database.nutritionProfileDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Profile {
        @Test
        fun `should be empty and maintain until saved`() = runTest {
            // when
            val profile = repository.profile.first()

            // then
            profile shouldBeEqualToComparingFields NutritionProfile(
                weightKg = null,
                heightCm = null,
                ageYears = null,
                sex = null,
                sportDays = emptySet(),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )
        }
    }

    @Nested
    inner class SaveProfile {
        @Test
        fun `should give back the saved profile`() = runTest {
            // given
            val profile = NutritionProfile(
                weightKg = 72.0,
                heightCm = 178.0,
                ageYears = 30,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                goal = NutritionGoal.GainMuscle,
                sendToHealthConnect = true,
            )

            // when
            repository.saveProfile(profile)

            // then
            repository.profile.first() shouldBeEqualToComparingFields profile
        }

        @Test
        fun `should replace the profile saved before`() = runTest {
            // given
            val first = NutritionProfile(
                weightKg = 72.0,
                heightCm = 178.0,
                ageYears = 30,
                sex = Sex.Male,
                sportDays = setOf(DayOfWeek.MONDAY),
                goal = NutritionGoal.Maintain,
                sendToHealthConnect = false,
            )
            repository.saveProfile(first)
            val second = first.copy(weightKg = 70.0, sportDays = emptySet(), goal = NutritionGoal.LoseFat)

            // when
            repository.saveProfile(second)

            // then
            repository.profile.first() shouldBeEqualToComparingFields second
        }
    }

    @Nested
    inner class SaveOverride {
        @Test
        fun `should have no override until one is saved`() = runTest {
            // when
            val overrides = repository.overrides.first()

            // then
            overrides.shouldBeEmpty()
        }

        @Test
        fun `should keep one override per nutrient`() = runTest {
            // given
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Protein, min = 100.0, max = 150.0))
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Salt, min = null, max = 4.0))

            // when
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Protein, min = 120.0, max = null))

            // then
            repository.overrides.first() shouldContainExactlyInAnyOrder listOf(
                NutrientZoneOverride(nutrient = Nutrient.Protein, min = 120.0, max = null),
                NutrientZoneOverride(nutrient = Nutrient.Salt, min = null, max = 4.0),
            )
        }
    }

    @Nested
    inner class ReplaceOverrides {
        @Test
        fun `should keep only the new overrides`() = runTest {
            // given
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Protein, min = 100.0, max = 150.0))
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = 60.0))

            // when
            repository.replaceOverrides(
                listOf(
                    NutrientZoneOverride(nutrient = Nutrient.Energy, min = 1_900.0, max = 2_300.0),
                    NutrientZoneOverride(nutrient = Nutrient.Protein, min = 130.0, max = 170.0),
                ),
            )

            // then
            repository.overrides.first() shouldContainExactlyInAnyOrder listOf(
                NutrientZoneOverride(nutrient = Nutrient.Energy, min = 1_900.0, max = 2_300.0),
                NutrientZoneOverride(nutrient = Nutrient.Protein, min = 130.0, max = 170.0),
            )
        }

        @Test
        fun `should remove every override when given none`() = runTest {
            // given
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Protein, min = 100.0, max = 150.0))

            // when
            repository.replaceOverrides(emptyList())

            // then
            repository.overrides.first().shouldBeEmpty()
        }
    }

    @Nested
    inner class DeleteOverride {
        @Test
        fun `should give the nutrient back its computed zone`() = runTest {
            // given
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Protein, min = 100.0, max = 150.0))
            repository.saveOverride(NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = 60.0))

            // when
            repository.deleteOverride(Nutrient.Protein)

            // then
            repository.overrides.first() shouldContainExactly listOf(
                NutrientZoneOverride(nutrient = Nutrient.Fibre, min = 30.0, max = 60.0),
            )
        }
    }
}
