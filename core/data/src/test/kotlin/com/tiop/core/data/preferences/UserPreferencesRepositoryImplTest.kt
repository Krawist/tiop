package com.tiop.core.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.TiopStyle
import com.tiop.core.engine.tip.NutritionTip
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
    inner class BaseCuisinePreference {
        @Test
        fun `should be cameroonian until changed`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val cuisine = repository.baseCuisine.first()

            // then
            cuisine shouldBe Cuisine.Cameroonian
        }

        @ParameterizedTest
        @EnumSource(Cuisine::class)
        fun `should give back the saved cuisine`(cuisine: Cuisine) = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setBaseCuisine(cuisine)

            // then
            repository.baseCuisine.first() shouldBe cuisine
        }
    }

    @Nested
    inner class ClaudeKeyPreference {
        @Test
        fun `should give back the saved key`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setClaudeKey("my-claude-key")

            // then
            repository.claudeKey.first() shouldBe "my-claude-key"
        }

        @Test
        fun `should forget the key`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())
            repository.setClaudeKey("my-claude-key")

            // when
            repository.setClaudeKey(null)

            // then
            repository.claudeKey.first().shouldBeNull()
        }
    }

    @Nested
    inner class ClaudeModelPreference {
        @Test
        fun `should ask claude fable 5_2 until changed`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val model = repository.claudeModel.first()

            // then
            model shouldBe "claude-fable-5-2"
        }

        @Test
        fun `should give back the saved model`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setClaudeModel("claude-sonnet-5-5")

            // then
            repository.claudeModel.first() shouldBe "claude-sonnet-5-5"
        }
    }

    @Nested
    inner class LastTipPreference {
        @Test
        fun `should have no tip until one is shown`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            val tip = repository.lastTip.first()

            // then
            tip.shouldBeNull()
        }

        @Test
        fun `should give back the tip shown last`() = runTest {
            // given
            val repository = UserPreferencesRepositoryImpl(dataStore())

            // when
            repository.setLastTip(NutritionTip.SaltCubes)

            // then
            repository.lastTip.first() shouldBe NutritionTip.SaltCubes
        }
    }
}
