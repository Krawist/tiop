package com.tiop.feature.recipes.detail

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeExclusionRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.meal.PortionRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.normalize.LineScalerImpl
import com.tiop.core.engine.nutrition.DailyNeedsImpl
import com.tiop.core.engine.nutrition.DishNutritionImpl
import com.tiop.core.engine.nutrition.NutrientStatusesImpl
import com.tiop.core.engine.nutrition.PortionNutritionRulesImpl
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class RecipeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val dishes = FakeDishRepository()
    private val preferences = FakeUserPreferencesRepository()
    private val exclusions = FakeExclusionRepository()
    private lateinit var viewModel: RecipeViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = RecipeViewModel(
            savedStateHandle = SavedStateHandle(mapOf("dishId" to "my-dish-id")),
            dishes = dishes,
            profiles = FakeNutritionProfileRepository(),
            preferences = preferences,
            exclusions = exclusions,
            rules = RecipeRulesImpl(
                ingredients = FakeIngredientRepository(),
                portions = PortionRulesImpl(),
                scaler = LineScalerImpl(),
                nutrition = PortionNutritionRulesImpl(
                    nutrition = DishNutritionImpl(),
                    needs = DailyNeedsImpl(),
                    statuses = NutrientStatusesImpl(),
                    clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
                ),
                clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
            ),
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class UiState {
        @Test
        fun `should start with the quantities for the household and name the foods kept out`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(userRemoved = false))
            preferences.householdSize.value = 3
            exclusions.add(ingredientIds = listOf("my-ingredient-id"), preparation = null, group = "Piment")
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val detail = viewModel.uiState.value.shouldBeInstanceOf<RecipeUiState.Shown>().detail
            detail.people shouldBe 3
            detail.kept shouldContainExactly listOf("Piment")
        }

        @Test
        fun `should tell a dish the user removed is missing`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(userRemoved = true))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.shouldBeInstanceOf<RecipeUiState.Missing>()
        }
    }

    @Nested
    inner class OnMorePeople {
        @Test
        fun `should cook for one person more`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(userRemoved = false))
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            // when
            viewModel.onMorePeople()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.shouldBeInstanceOf<RecipeUiState.Shown>().detail.people shouldBe 2
        }
    }

    @Nested
    inner class OnFewerPeople {
        @Test
        fun `should never cook for less than one person`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(userRemoved = false))
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            // when
            viewModel.onFewerPeople()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.shouldBeInstanceOf<RecipeUiState.Shown>().detail.people shouldBe 1
        }
    }

    /** Returns the recipe « my-dish-id » without lines, [userRemoved] or not. */
    private fun recipe(userRemoved: Boolean) = Recipe(
        dish = Dish(
            id = "my-dish-id",
            name = "my-name",
            servings = 4,
            prepMinutes = null,
            keepsDays = 1,
            tags = emptySet(),
            area = null,
            category = null,
            bought = false,
            photoUrl = null,
            videoUrl = null,
            userEdited = false,
            userRemoved = userRemoved,
        ),
        ingredients = emptyList(),
        steps = emptyList(),
        origins = emptyList(),
    )
}
