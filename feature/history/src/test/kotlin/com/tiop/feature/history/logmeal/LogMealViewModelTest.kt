package com.tiop.feature.history.logmeal

import androidx.lifecycle.SavedStateHandle
import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.meal.FakeMealLogger
import com.tiop.core.data.meal.MealEntry
import com.tiop.core.data.meal.MealGuess
import com.tiop.core.data.place.FakeLocationReader
import com.tiop.core.data.place.FakePlaceRepository
import com.tiop.core.data.recognize.FakeMealPhotos
import com.tiop.core.data.recognize.FakeMealRecognizer
import com.tiop.core.engine.meal.PortionSize
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import com.tiop.core.engine.place.PlaceRulesImpl
import com.tiop.core.engine.recognize.GuessConfidence
import com.tiop.core.engine.recognize.PhotoGuess
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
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
internal class LogMealViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val dishes = FakeDishRepository()
    private val logger = FakeMealLogger()
    private val places = FakePlaceRepository()
    private val location = FakeLocationReader()
    private val recognizer = FakeMealRecognizer()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    inner class UiState {
        @Test
        fun `should ask first about the dish just cooked`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            logger.guessed = listOf(MealGuess(dishId = "my-dish-id-2", name = "Eru", leftover = true))
            val viewModel = viewModel(dishId = "my-dish-id-1", cookedPortions = 3)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value
            state.guess shouldBe DishChoice(id = "my-dish-id-1", name = "Ndolé")
            state.reason shouldBe GuessReason.Cooked
            state.chosen shouldBe DishChoice(id = "my-dish-id-1", name = "Ndolé")
        }

        @Test
        fun `should ask about a leftover and offer the next guess`() = runTest(dispatcher) {
            // given
            logger.guessed = listOf(
                MealGuess(dishId = "my-dish-id-1", name = "Ndolé", leftover = true),
                MealGuess(dishId = "my-dish-id-2", name = "Eru", leftover = false),
            )
            val viewModel = viewModel(dishId = null, cookedPortions = 0)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value
            state.reason shouldBe GuessReason.Leftover
            state.other shouldBe DishChoice(id = "my-dish-id-2", name = "Eru")
        }
    }

    @Nested
    inner class OnQueryChange {
        @Test
        fun `should find the dishes whatever their accents`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru"))
            val viewModel = viewModel(dishId = null, cookedPortions = 0)
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onSearching(true)

            // when
            viewModel.onQueryChange("ndole")
            advanceUntilIdle()

            // then
            viewModel.uiState.value.results shouldContainExactly listOf(DishChoice(id = "my-dish-id-1", name = "Ndolé"))
        }
    }

    @Nested
    inner class OnCreateDish {
        @Test
        fun `should create the dish searched and choose it`() = runTest(dispatcher) {
            // given
            val viewModel = viewModel(dishId = null, cookedPortions = 0)
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onSearching(true)
            viewModel.onQueryChange("Poulet DG")

            // when
            viewModel.onCreateDish()
            advanceUntilIdle()

            // then
            logger.created shouldContainExactly listOf("Poulet DG")
            viewModel.uiState.value.chosen shouldBe DishChoice(id = "created-1", name = "Poulet DG")
        }
    }

    @Nested
    inner class OnSave {
        @Test
        fun `should record the dish just cooked with the portions cooked`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            val viewModel = viewModel(dishId = "my-dish-id", cookedPortions = 3)
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()
            viewModel.onSizeSelected(PortionSize.Large)

            // when
            viewModel.onSave()
            advanceUntilIdle()

            // then
            logger.logged.single() shouldBeEqualToComparingFields MealEntry(
                dishId = "my-dish-id",
                size = PortionSize.Large,
                bought = false,
                priceFcfa = null,
                placeId = null,
                cookedPortions = 3,
                expenseId = null,
                photoUri = null,
            )
            viewModel.uiState.value.saved.shouldBeTrue()
        }

        @Test
        fun `should record a bought meal with its price and no portions cooked`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            val viewModel = viewModel(dishId = "my-dish-id", cookedPortions = 3)
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()
            viewModel.onBoughtSelected(true)
            viewModel.onPriceChange("1 500 F")

            // when
            viewModel.onSave()
            advanceUntilIdle()

            // then
            val entry = logger.logged.single()
            entry.priceFcfa.shouldNotBeNull() shouldBe 1_500
            entry.cookedPortions shouldBe null
        }
    }

    /** Returns the view model of a meal of the dish [dishId] cooked in [cookedPortions] portions, if any. */
    @Nested
    inner class OnLocate {
        @Test
        fun `should pick the place the user stands at`() = runTest(dispatcher) {
            // given
            places.save(
                Place(
                    id = "my-place-id",
                    name = "my-name",
                    position = GeoPoint(latitude = 3.8480, longitude = 11.5021),
                    opensAt = null,
                    closesAt = null,
                    toTry = false,
                ),
            )
            location.position = GeoPoint(latitude = 3.8481, longitude = 11.5021)
            val viewModel = viewModel(dishId = null, cookedPortions = 0)
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.place.onLocate()
            advanceUntilIdle()

            // then
            viewModel.uiState.value.place.chosenId shouldBe "my-place-id"
        }
    }

    @Nested
    inner class OnSaveAtANewPlace {
        @Test
        fun `should create the place named where the user stands`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "my-name"))
            location.position = GeoPoint(latitude = 3.8480, longitude = 11.5021)
            val viewModel = viewModel(dishId = "my-dish-id", cookedPortions = 0)
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()
            viewModel.onBoughtSelected(true)
            viewModel.place.onLocate()
            advanceUntilIdle()
            viewModel.place.onPlaceNameChange("Chez Mama Rose")

            // when
            viewModel.onSave()
            advanceUntilIdle()

            // then
            val place = places.saved.value.values.single()
            place.name shouldBe "Chez Mama Rose"
            logger.logged.single().placeId shouldBe place.id
        }
    }

    @Nested
    inner class OnSaveForAnExpense {
        @Test
        fun `should record a meal bought at the price of the expense, answering it`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "my-name"))
            val viewModel = viewModel(dishId = null, cookedPortions = 0, expenseId = "my-expense-id", priceFcfa = 2500)
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()
            viewModel.onChoose(DishChoice(id = "my-dish-id", name = "my-name"))

            // when
            viewModel.onSave()
            advanceUntilIdle()

            // then
            val entry = logger.logged.single()
            entry.bought shouldBe true
            entry.priceFcfa shouldBe 2500
            entry.expenseId shouldBe "my-expense-id"
        }
    }

    @Nested
    inner class OnPhoto {
        @Test
        fun `should ask about the dish seen and offer the second one`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru"))
            recognizer.guess = PhotoGuess(
                dishId = "my-dish-id-1",
                confidence = GuessConfidence.Medium,
                alternativeId = "my-dish-id-2",
            )
            val viewModel = viewModel(dishId = null, cookedPortions = 0)
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            // when
            viewModel.onPhoto(byteArrayOf(1))
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value
            state.guess shouldBe DishChoice(id = "my-dish-id-1", name = "Ndolé")
            state.other shouldBe DishChoice(id = "my-dish-id-2", name = "Eru")
            state.reason shouldBe GuessReason.Photo
        }

        @Test
        fun `should open the search when no dish is seen`() = runTest(dispatcher) {
            // given
            val viewModel = viewModel(dishId = null, cookedPortions = 0)
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            // when
            viewModel.onPhoto(byteArrayOf(1))
            advanceUntilIdle()

            // then
            viewModel.uiState.value.searching shouldBe true
        }
    }

    /** Returns the view model of the screen opened with these arguments of its route. */
    private fun viewModel(dishId: String?, cookedPortions: Int, expenseId: String? = null, priceFcfa: Int = 0) =
        LogMealViewModel(
            savedStateHandle = SavedStateHandle(
                listOfNotNull(
                    dishId?.let { "dishId" to it },
                    "cookedPortions" to cookedPortions,
                    expenseId?.let { "expenseId" to it },
                    "priceFcfa" to priceFcfa,
                ).toMap(),
            ),
            dishes = dishes,
            logger = logger,
            tools = LogMealTools(
                places = places,
                location = location,
                rules = PlaceRulesImpl(),
                recognizer = recognizer,
                photos = FakeMealPhotos(),
            ),
        )

    /** Returns a recipe of the dish [id] named [name], without lines. */
    private fun recipe(id: String, name: String) = Recipe(
        dish = Dish(
            id = id,
            name = name,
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
            userRemoved = false,
        ),
        ingredients = emptyList(),
        steps = emptyList(),
        origins = emptyList(),
    )
}
