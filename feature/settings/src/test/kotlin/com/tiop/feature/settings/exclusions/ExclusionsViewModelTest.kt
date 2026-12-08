package com.tiop.feature.settings.exclusions

import com.tiop.core.data.catalogue.FakeExclusionRepository
import com.tiop.core.data.catalogue.FakeIngredientRepository
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.IngredientCategory
import com.tiop.core.engine.model.IngredientSource
import com.tiop.core.engine.model.Preparation
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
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
internal class ExclusionsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val ingredients = FakeIngredientRepository()
    private val exclusions = FakeExclusionRepository()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class OnQueryChange {
        @Test
        fun `should find every variant of the food searched`() = runTest(dispatcher) {
            // given
            ingredients.save(
                listOf(
                    Ingredient(
                        id = "my-id-1",
                        name = "Piment, frais, cru",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-1",
                    ),
                    Ingredient(
                        id = "my-id-2",
                        name = "Piment rouge, séché",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-2",
                    ),
                ),
            )
            val viewModel = ExclusionsViewModel(ingredients = ingredients, exclusions = exclusions)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onQueryChange("piment")
            advanceUntilIdle()

            // then
            viewModel.uiState.value.results.map { it.id } shouldContainExactlyInAnyOrder listOf("my-id-1", "my-id-2")
        }

        @Test
        fun `should search nothing with less than two letters`() = runTest(dispatcher) {
            // given
            ingredients.save(
                listOf(
                    Ingredient(
                        id = "my-id-1",
                        name = "Piment, frais, cru",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-1",
                    ),
                    Ingredient(
                        id = "my-id-2",
                        name = "Piment rouge, séché",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-2",
                    ),
                ),
            )
            val viewModel = ExclusionsViewModel(ingredients = ingredients, exclusions = exclusions)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onQueryChange("p")
            advanceUntilIdle()

            // then
            viewModel.uiState.value.results.shouldBeEmpty()
        }
    }

    @Nested
    inner class OnToggleAll {
        @Test
        fun `should tick every variant found, then untick them`() = runTest(dispatcher) {
            // given
            ingredients.save(
                listOf(
                    Ingredient(
                        id = "my-id-1",
                        name = "Piment, frais, cru",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-1",
                    ),
                    Ingredient(
                        id = "my-id-2",
                        name = "Piment rouge, séché",
                        category = IngredientCategory.Condiment,
                        nutrients = emptyMap(),
                        sugars = null,
                        addedSugar = false,
                        densityGramsPerMl = null,
                        pieceGrams = null,
                        source = IngredientSource.Fao,
                        sourceCode = "my-source-code-2",
                    ),
                ),
            )
            val viewModel = ExclusionsViewModel(ingredients = ingredients, exclusions = exclusions)
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onQueryChange("piment")
            advanceUntilIdle()

            // when
            viewModel.onToggleAll()
            advanceUntilIdle()
            val allTicked = viewModel.uiState.value.selected
            viewModel.onToggleAll()
            advanceUntilIdle()

            // then
            allTicked shouldContainExactlyInAnyOrder listOf("my-id-1", "my-id-2")
            viewModel.uiState.value.selected.shouldBeEmpty()
        }
    }

    @Nested
    inner class OnExclude {
        @Test
        fun `should keep the ticked variants out under the food searched, then clear the search`() =
            runTest(dispatcher) {
                // given
                ingredients.save(
                    listOf(
                        Ingredient(
                            id = "my-id-1",
                            name = "Piment, frais, cru",
                            category = IngredientCategory.Condiment,
                            nutrients = emptyMap(),
                            sugars = null,
                            addedSugar = false,
                            densityGramsPerMl = null,
                            pieceGrams = null,
                            source = IngredientSource.Fao,
                            sourceCode = "my-source-code-1",
                        ),
                        Ingredient(
                            id = "my-id-2",
                            name = "Piment rouge, séché",
                            category = IngredientCategory.Condiment,
                            nutrients = emptyMap(),
                            sugars = null,
                            addedSugar = false,
                            densityGramsPerMl = null,
                            pieceGrams = null,
                            source = IngredientSource.Fao,
                            sourceCode = "my-source-code-2",
                        ),
                    ),
                )
                val viewModel = ExclusionsViewModel(ingredients = ingredients, exclusions = exclusions)
                backgroundScope.launch { viewModel.uiState.collect() }
                viewModel.onQueryChange("piment")
                advanceUntilIdle()
                viewModel.onToggleAll()
                viewModel.onRawOnlyChange(true)
                advanceUntilIdle()

                // when
                viewModel.onExclude()
                advanceUntilIdle()

                // then
                exclusions.exclusions.value.map { it.ingredientId to it.group } shouldContainExactlyInAnyOrder listOf(
                    "my-id-1" to "Piment",
                    "my-id-2" to "Piment",
                )
                exclusions.exclusions.value.map { it.preparation }.toSet() shouldBe setOf(Preparation.Raw)
                viewModel.uiState.value.query shouldBe ""
            }
    }

    @Nested
    inner class OnRemove {
        @Test
        fun `should let every variant of the food back`() = runTest(dispatcher) {
            // given
            exclusions.add(ingredientIds = listOf("my-id-1", "my-id-2"), preparation = null, group = "Piment")
            val viewModel = ExclusionsViewModel(ingredients = ingredients, exclusions = exclusions)
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()
            val group = viewModel.uiState.value.groups.shouldNotBeNull().single()

            // when
            viewModel.onRemove(group)
            advanceUntilIdle()

            // then
            exclusions.exclusions.value.shouldBeEmpty()
        }

        @Test
        fun `should group the foods kept out by the food chosen and the preparation`() = runTest(dispatcher) {
            // given
            exclusions.add(ingredientIds = listOf("my-id-1", "my-id-2"), preparation = null, group = "Piment")
            exclusions.add(ingredientIds = listOf("my-id-3"), preparation = Preparation.Raw, group = "Oignon")
            val viewModel = ExclusionsViewModel(ingredients = ingredients, exclusions = exclusions)

            // when
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            // then
            viewModel.uiState.value.groups.shouldNotBeNull().map { it.name to it.exclusions.size } shouldContainExactly
                listOf(
                    "Oignon" to 1,
                    "Piment" to 2,
                )
        }
    }
}
