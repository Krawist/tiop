package com.tiop.feature.recipes.pantry

import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.data.pantry.FakePantryFinder
import com.tiop.core.data.pantry.FakePantryRepository
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.pantry.PantryFood
import com.tiop.core.engine.pantry.PantryGroup
import com.tiop.core.engine.pantry.PantryItem
import com.tiop.core.engine.pantry.PantryRulesImpl
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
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
internal class PantryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val pantry = FakePantryRepository()
    private val finder = FakePantryFinder()
    private val ingredients = FakeIngredientRepository()
    private lateinit var viewModel: PantryViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel =
            PantryViewModel(pantry = pantry, finder = finder, ingredients = ingredients, rules = PantryRulesImpl())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class UiState {
        @Test
        fun `should put the foods in the group of their kind`() = runTest(dispatcher) {
            // given
            ingredients.save(listOf(ingredient(id = "my-ingredient-id-1", IngredientCategory.Fish)))
            pantry.save(listOf(PantryItem(ingredientId = "my-ingredient-id-1", label = "Thon", present = true)))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.shelves.map { it.group } shouldContainExactly listOf(PantryGroup.Protein)
        }
    }

    @Nested
    inner class OnSay {
        @Test
        fun `should tick the foods said, keeping the label of those already there`() = runTest(dispatcher) {
            // given
            pantry.save(listOf(PantryItem(ingredientId = "my-ingredient-id-1", label = "Riz", present = false)))
            finder.foods = listOf(
                PantryFood(ingredientId = "my-ingredient-id-1", label = "Du riz"),
                PantryFood(ingredientId = "my-ingredient-id-2", label = "Thon"),
            )

            // when
            viewModel.onSay("du riz et du thon")
            advanceUntilIdle()

            // then
            pantry.saved.value.values shouldContainExactlyInAnyOrder listOf(
                PantryItem(ingredientId = "my-ingredient-id-1", label = "Riz", present = true),
                PantryItem(ingredientId = "my-ingredient-id-2", label = "Thon", present = true),
            )
        }

        @Test
        fun `should say how many foods were found`() = runTest(dispatcher) {
            // given
            finder.foods = listOf(PantryFood(ingredientId = "my-ingredient-id", label = "Thon"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onSay("du thon")
            advanceUntilIdle()

            // then
            viewModel.uiState.value.found shouldBe 1
        }
    }

    @Nested
    inner class OnSeed {
        @Test
        fun `should put the usual foods, unticked, in an empty fridge`() = runTest(dispatcher) {
            // given
            finder.foods = listOf(PantryFood(ingredientId = "my-ingredient-id", label = "riz"))

            // when
            viewModel.onSeed(listOf("Riz"))
            advanceUntilIdle()

            // then
            pantry.saved.value.values shouldContainExactly listOf(
                PantryItem(ingredientId = "my-ingredient-id", label = "Riz", present = false),
            )
        }

        @Test
        fun `should leave a fridge with foods as it is`() = runTest(dispatcher) {
            // given
            pantry.save(listOf(PantryItem(ingredientId = "my-ingredient-id-1", label = "Thon", present = true)))
            finder.foods = listOf(PantryFood(ingredientId = "my-ingredient-id-2", label = "riz"))

            // when
            viewModel.onSeed(listOf("Riz"))
            advanceUntilIdle()

            // then
            pantry.saved.value.keys shouldContainExactly setOf("my-ingredient-id-1")
        }
    }

    /** Returns the ingredient [id] of the [category]. */
    private fun ingredient(id: String, category: IngredientCategory) = Ingredient(
        id = id,
        name = "my-name",
        category = category,
        nutrients = emptyMap(),
        sugars = null,
        addedSugar = false,
        densityGramsPerMl = null,
        pieceGrams = null,
        source = IngredientSource.Fao,
        sourceCode = null,
    )
}
