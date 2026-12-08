package com.tiop.feature.settings

import com.tiop.core.ai.FakeAiKeyRepository
import com.tiop.core.ai.KeyCheck
import com.tiop.core.data.catalogue.FakeExclusionRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.model.Preparation
import com.tiop.core.engine.model.TiopStyle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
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
import org.junit.jupiter.params.provider.ValueSource

@OptIn(ExperimentalCoroutinesApi::class)
internal class SettingsViewModelTest {
    private val preferences = FakeUserPreferencesRepository()
    private val profiles = FakeNutritionProfileRepository()
    private val keys = FakeAiKeyRepository()
    private val ingredients = FakeIngredientRepository()
    private val exclusions = FakeExclusionRepository()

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
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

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
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            viewModel.onStyleSelected(TiopStyle.Glass)

            // then
            preferences.style.value shouldBe TiopStyle.Glass
        }
    }

    @Nested
    inner class SaveHouseholdSize {
        @Test
        fun `should save a number of people`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            val saved = viewModel.saveHouseholdSize("3")

            // then
            saved.shouldBeTrue()
            preferences.householdSize.value shouldBe 3
        }

        @ParameterizedTest
        @ValueSource(strings = ["0", "21", "deux"])
        fun `should refuse what is not a number of people`(text: String) = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            val saved = viewModel.saveHouseholdSize(text)

            // then
            saved.shouldBeFalse()
            preferences.householdSize.value shouldBe 1
        }
    }

    @Nested
    inner class SaveFirstName {
        @Test
        fun `should save the first name without its spaces`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            viewModel.saveFirstName(" Krawist ")

            // then
            preferences.firstName.value shouldBe "Krawist"
        }
    }

    @Nested
    inner class OnBaseCuisineSelected {
        @Test
        fun `should save the base cuisine`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            viewModel.onBaseCuisineSelected(Cuisine.WestAfrican)

            // then
            preferences.baseCuisine.value shouldBe Cuisine.WestAfrican
        }
    }

    @Nested
    inner class OnClaudeModelSelected {
        @Test
        fun `should save the chosen model`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            viewModel.onClaudeModelSelected("claude-sonnet-5-5")

            // then
            preferences.claudeModel.value shouldBe "claude-sonnet-5-5"
        }
    }

    @Nested
    inner class ClearClaudeKey {
        @Test
        fun `should forget the key`() = runTest {
            // given
            keys.saveClaudeKey("sk-ant-my-key")
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            viewModel.clearClaudeKey()

            // then
            keys.savedClaudeKey.value.shouldBeNull()
        }
    }

    @Nested
    inner class SaveClaudeKey {
        @Test
        fun `should give back what anthropic says of the key`() = runTest {
            // given
            keys.check = KeyCheck.Refused
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            val check = viewModel.saveClaudeKey("sk-ant-my-key")

            // then
            check shouldBe KeyCheck.Refused
        }
    }

    @Nested
    inner class AddExclusion {
        @Test
        fun `should keep the food out only raw`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            viewModel.addExclusion(ingredientId = "my-ingredient-id", preparation = Preparation.Raw)

            // then
            exclusions.exclusions.value shouldContainExactly listOf(
                Exclusion(
                    ingredientId = "my-ingredient-id",
                    ingredientName = "my-ingredient-id",
                    preparation = Preparation.Raw,
                ),
            )
        }
    }

    @Nested
    inner class SearchIngredients {
        @Test
        fun `should search nothing for an empty text`() = runTest {
            // given
            val viewModel = SettingsViewModel(
                preferences = preferences,
                profiles = profiles,
                keys = keys,
                ingredients = ingredients,
                exclusions = exclusions,
            )

            // when
            val found = viewModel.searchIngredients("  ")

            // then
            found.shouldBeEmpty()
        }
    }
}
