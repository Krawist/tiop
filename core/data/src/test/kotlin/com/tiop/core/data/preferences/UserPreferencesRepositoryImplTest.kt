package com.tiop.core.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.TiopStyle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class UserPreferencesRepositoryImplTest {
    @TempDir
    lateinit var folder: File

    // A DataStore in a file of the test's own folder, closed with the test's scope.
    private fun TestScope.dataStore() = PreferenceDataStoreFactory.create(scope = backgroundScope) {
        File(folder, "user_preferences.preferences_pb")
    }

    @Nested
    inner class OnboardingCompleted {
        @Test
        fun `should not be completed until the user goes through it`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val completed = repository.onboardingCompleted.first()

            // then
            completed.shouldBeFalse()
        }

        @Test
        fun `should be completed once saved`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setOnboardingCompleted()

            // then
            repository.onboardingCompleted.first().shouldBeTrue()
        }
    }

    @Nested
    inner class FirstName {
        @Test
        fun `should have no first name until the user gives it`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val firstName = repository.firstName.first()

            // then
            firstName.shouldBeNull()
        }

        @Test
        fun `should give back the saved first name`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setFirstName("my-first-name")

            // then
            repository.firstName.first() shouldBe "my-first-name"
        }
    }

    @Nested
    inner class MealsPerDay {
        @Test
        fun `should be one meal a day until changed`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val mealsPerDay = repository.mealsPerDay.first()

            // then
            mealsPerDay shouldBe 1
        }

        @Test
        fun `should give back the saved number of meals`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setMealsPerDay(3)

            // then
            repository.mealsPerDay.first() shouldBe 3
        }
    }

    @Nested
    inner class HouseholdSize {
        @Test
        fun `should cook for one person until changed`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val householdSize = repository.householdSize.first()

            // then
            householdSize shouldBe 1
        }

        @Test
        fun `should give back the saved number of people`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setHouseholdSize(4)

            // then
            repository.householdSize.first() shouldBe 4
        }
    }

    @Nested
    inner class Style {
        @Test
        fun `should be classic until changed`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val style = repository.style.first()

            // then
            style shouldBe TiopStyle.Classic
        }

        @ParameterizedTest
        @EnumSource(TiopStyle::class)
        fun `should give back the saved style`(style: TiopStyle) = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setStyle(style)

            // then
            repository.style.first() shouldBe style
        }

        @Test
        fun `should be classic when the saved style is unknown`() = runTest {
            // given
            val dataStore = dataStore()
            dataStore.edit { it[stringPreferencesKey("style")] = "my-style" }
            val repository = UserPreferencesRepositoryImpl(dataStore)

            // when
            val style = repository.style.first()

            // then
            style shouldBe TiopStyle.Classic
        }
    }

    @Nested
    inner class NutritionGoalPreference {
        @Test
        fun `should maintain until changed`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val goal = repository.nutritionGoal.first()

            // then
            goal shouldBe NutritionGoal.Maintain
        }

        @ParameterizedTest
        @EnumSource(NutritionGoal::class)
        fun `should give back the saved goal`(goal: NutritionGoal) = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setNutritionGoal(goal)

            // then
            repository.nutritionGoal.first() shouldBe goal
        }
    }
}
