package com.tiop.feature.recipes

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.catalogue.FakeExclusionRepository
import com.tiop.core.data.discover.DiscoveryResult
import com.tiop.core.data.discover.FakeRecipeDiscovery
import com.tiop.core.data.pantry.FakeCookableReader
import com.tiop.core.engine.catalogue.ExclusionRulesImpl
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.DishIngredient
import com.tiop.core.engine.model.DishTags
import com.tiop.core.engine.model.Recipe
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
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
internal class RecipesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val dishes = FakeDishRepository()
    private val exclusions = FakeExclusionRepository()
    private val cookable = FakeCookableReader()
    private val discovery = FakeRecipeDiscovery()
    private lateinit var viewModel: RecipesViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = RecipesViewModel(
            dishes = dishes,
            exclusions = exclusions,
            rules = ExclusionRulesImpl(),
            cookable = cookable,
            discovery = discovery,
            clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class UiState {
        @Test
        fun `should leave out the dishes that break an exclusion`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé", ingredientId = "my-ingredient-id-1"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru", ingredientId = "my-ingredient-id-2"))
            exclusions.add(ingredientIds = listOf("my-ingredient-id-2"), preparation = null, group = "my-group")
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.sections.flatMap { it.items }.map { it.id } shouldContainExactly
                listOf("my-dish-id-1")
        }

        @Test
        fun `should show the quick dishes but the picked one`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Omelette", minutes = 10))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Salade", minutes = 15))
            dishes.saveRecipe(recipe(id = "my-dish-id-3", name = "Ndolé", minutes = 90))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value
            val pick = state.pick.shouldNotBeNull()
            state.quick.map { it.id }.toSet() shouldBe (setOf("my-dish-id-1", "my-dish-id-2") - pick.id)
        }

        @Test
        fun `should group the dishes by kind, the largest first and the unknown kind last`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Gâteau", category = "Dessert"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Ndolé", category = null))
            dishes.saveRecipe(recipe(id = "my-dish-id-3", name = "Poulet DG", category = "Chicken"))
            dishes.saveRecipe(recipe(id = "my-dish-id-4", name = "Yassa", category = "Chicken"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.sections.map { it.category } shouldContainExactly listOf("Chicken", "Dessert", null)
        }

        @Test
        fun `should show the dishes the fridge makes, but those that break an exclusion`() = runTest(dispatcher) {
            // given
            val kept = recipe(id = "my-dish-id-1", name = "Ndolé", ingredientId = "my-ingredient-id-1")
            val excluded = recipe(id = "my-dish-id-2", name = "Eru", ingredientId = "my-ingredient-id-2")
            dishes.saveRecipe(kept)
            dishes.saveRecipe(excluded)
            exclusions.add(ingredientIds = listOf("my-ingredient-id-2"), preparation = null, group = "my-group")
            cookable.dishes.value = dishes.summaries.first()
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.fromPantry.map { it.id } shouldContainExactly listOf("my-dish-id-1")
        }
    }

    @Nested
    inner class OnQueryChange {
        @Test
        fun `should find a dish whatever its accents and case`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onQueryChange("NDOLE")
            advanceUntilIdle()

            // then
            viewModel.uiState.value.sections.flatMap { it.items }.map { it.id } shouldContainExactly
                listOf("my-dish-id-1")
        }
    }

    @Nested
    inner class OnFilterSelected {
        @Test
        fun `should keep the dishes of 20 minutes or less for « Rapide »`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Omelette", minutes = 20))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Ndolé", minutes = 90))
            dishes.saveRecipe(recipe(id = "my-dish-id-3", name = "Eru", minutes = null))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onFilterSelected(RecipeFilter.Quick)
            advanceUntilIdle()

            // then
            viewModel.uiState.value.sections.flatMap { it.items }.map { it.id } shouldContainExactly
                listOf("my-dish-id-1")
        }

        @Test
        fun `should keep the desserts for « Sucré »`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Gâteau", category = "Dessert"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Ndolé", category = "Beef"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onFilterSelected(RecipeFilter.Sweet)
            advanceUntilIdle()

            // then
            viewModel.uiState.value.sections.flatMap { it.items }.map { it.id } shouldContainExactly
                listOf("my-dish-id-1")
        }
    }

    @Nested
    inner class OnSurprise {
        @Test
        fun `should pick another dish`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru"))
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()
            val first = viewModel.uiState.value.pick.shouldNotBeNull()

            // when
            viewModel.onSurprise()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.pick.shouldNotBeNull().id shouldNotBe first.id
        }
    }

    @Nested
    inner class News {
        @Test
        fun `should offer the recipes discovered made in an hour or less`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Teriyaki", minutes = 30, discovered = true))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Cassoulet", minutes = 180, discovered = true))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.news.map { it.id } shouldContainExactly listOf("my-dish-id-1")
        }
    }

    @Nested
    inner class OnSearchOnline {
        @Test
        fun `should show the recipes the sources found for the search`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Teriyaki", discovered = true))
            discovery.result = DiscoveryResult.Found(listOf("my-dish-id"))
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onQueryChange(" teriyaki ")

            // when
            viewModel.onSearchOnline()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.onlineItems.map { it.id } shouldContainExactly listOf("my-dish-id")
            discovery.searched shouldContainExactly listOf("teriyaki")
        }

        @Test
        fun `should say the sources cannot be reached`() = runTest(dispatcher) {
            // given
            discovery.result = DiscoveryResult.Offline
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onQueryChange("teriyaki")

            // when
            viewModel.onSearchOnline()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.online shouldBe OnlineStatus.Offline
        }
    }

    @Nested
    inner class OnDiscover {
        @Test
        fun `should open the recipe found`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Teriyaki", discovered = true))
            discovery.result = DiscoveryResult.Found(listOf("my-dish-id"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onDiscover()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.opened shouldBe "my-dish-id"
        }

        @Test
        fun `should ask again when the recipe found breaks an exclusion`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(
                recipe(id = "my-dish-id", name = "Teriyaki", ingredientId = "my-ingredient-id", discovered = true),
            )
            exclusions.add(ingredientIds = listOf("my-ingredient-id"), preparation = null, group = "my-group")
            discovery.result = DiscoveryResult.Found(listOf("my-dish-id"))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onDiscover()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.opened.shouldBeNull()
            discovery.discoveries shouldBe 3
        }
    }

    /** Returns a recipe of the dish [id] cooked at home, with one line of the ingredient [ingredientId]. */
    private fun recipe(
        id: String,
        name: String,
        minutes: Int? = null,
        category: String? = null,
        ingredientId: String = "my-ingredient-id",
        discovered: Boolean = false,
    ) = Recipe(
        dish = Dish(
            id = id,
            name = name,
            servings = 4,
            prepMinutes = minutes,
            keepsDays = 1,
            tags = if (discovered) setOf(DishTags.DISCOVERED) else emptySet(),
            area = null,
            category = category,
            bought = false,
            photoUrl = null,
            videoUrl = null,
            userEdited = false,
            userRemoved = false,
        ),
        ingredients = listOf(
            DishIngredient(ingredientId = ingredientId, gramsPerPortion = 100.0, preparation = null, text = "my-text"),
        ),
        steps = emptyList(),
        origins = emptyList(),
    )
}
