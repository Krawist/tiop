package com.tiop.feature.today

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.cauri.FakeCauriExpenses
import com.tiop.core.data.cauri.FakeCauriLink
import com.tiop.core.data.cauri.PendingExpense
import com.tiop.core.data.meal.FakeLeftoverRepository
import com.tiop.core.data.meal.FakeSuggester
import com.tiop.core.data.meal.FakeWeekReview
import com.tiop.core.data.place.FakePlaceReader
import com.tiop.core.data.place.PlaceSummary
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.design.component.WeekDayState
import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseKind
import com.tiop.core.engine.expense.FoodExpenseState
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import com.tiop.core.engine.suggest.Suggestion
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason
import com.tiop.core.engine.suggest.Suggestions
import com.tiop.core.engine.week.JudgedMeal
import com.tiop.core.engine.week.MealBalance
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.equality.shouldBeEqualToComparingFields
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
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
internal class TodayViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val review = FakeWeekReview()
    private val suggester = FakeSuggester()
    private val dishes = FakeDishRepository()
    private val places = FakePlaceReader()
    private val expenses = FakeCauriExpenses()
    private val cauri = FakeCauriLink()
    private lateinit var viewModel: TodayViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        // 2026-12-08 is a Tuesday.
        viewModel = TodayViewModel(
            preferences = FakeUserPreferencesRepository(),
            review = review,
            suggester = suggester,
            stores = TodayStores(
                dishes = dishes,
                leftovers = FakeLeftoverRepository(),
                places = places,
                expenses = expenses,
                cauri = cauri,
            ),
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
        fun `should show the dish suggested with its name`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            suggester.suggested.value = Suggestions(main = suggestion("my-dish-id"), alternatives = emptyList())
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.suggestion.shouldNotBeNull().name shouldBe "Ndolé"
        }

        @Test
        fun `should show the days of the week, a balanced Monday and today`() = runTest(dispatcher) {
            // given
            review.meals.value = listOf(
                JudgedMeal(
                    date = LocalDate.parse("2026-12-07"),
                    dishId = "my-dish-id",
                    origin = MealOrigin.Cooked,
                    balance = MealBalance(green = true, protein = true),
                ),
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.days shouldContainExactly
                listOf(WeekDayState.Balanced, WeekDayState.Today) + List(5) { WeekDayState.Coming }
        }

        @Test
        fun `should show the meal already logged today`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Eru"))
            review.meals.value = listOf(
                JudgedMeal(
                    date = LocalDate.parse("2026-12-08"),
                    dishId = "my-dish-id",
                    origin = MealOrigin.Cooked,
                    balance = MealBalance(green = true, protein = false),
                ),
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.eatenToday shouldBe "Eru"
        }
    }

    @Nested
    inner class OnGo {
        @Test
        fun `should send the estimated expense of the dish to buy to Cauri`() = runTest(dispatcher) {
            // given
            val place = Place(
                id = "my-place-id",
                name = "Chez Mama Rose",
                position = GeoPoint(latitude = 3.87, longitude = 11.52),
                opensAt = null,
                closesAt = null,
                toTry = false,
            )

            // when
            viewModel.onGo(
                SuggestedDish(
                    dishId = "my-dish-id",
                    name = "Poisson braisé",
                    kind = SuggestionKind.Buy,
                    reason = SuggestionReason.Quick,
                    minutes = null,
                    buy = BuyPlace(place = place, priceFcfa = 2500, visits = 4),
                ),
            )
            advanceUntilIdle()

            // then
            cauri.sent.single() shouldBeEqualToComparingFields PendingExpense(
                reference = "tiop-buy-2026-12-08-my-dish-id",
                amountFcfa = 2500,
                merchant = "Chez Mama Rose",
                latitude = 3.87,
                longitude = 11.52,
                note = "Poisson braisé",
            )
        }
    }

    @Nested
    inner class Question {
        @Test
        fun `should ask about the oldest expense with the place of its name`() = runTest(dispatcher) {
            // given
            places.summaries.value = listOf(
                PlaceSummary(
                    place = Place(
                        id = "my-place-id",
                        name = "Chez Mama Rose",
                        position = GeoPoint(latitude = 3.87, longitude = 11.52),
                        opensAt = null,
                        closesAt = null,
                        toTry = false,
                    ),
                    dishes = emptyList(),
                    visits = emptyList(),
                ),
            )
            expenses.toAsk.value = listOf(
                FoodExpense(
                    id = "my-expense-id",
                    amountFcfa = 2500,
                    spentAt = Instant.parse("2026-12-08T09:00:00Z"),
                    merchant = "chez mama rose",
                    kind = FoodExpenseKind.Restaurant,
                    state = FoodExpenseState.Pending,
                    mealId = null,
                ),
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.question.shouldNotBeNull() shouldBeEqualToComparingFields ExpenseQuestion(
                expenseId = "my-expense-id",
                amountFcfa = 2500,
                spentAt = Instant.parse("2026-12-08T09:00:00Z"),
                merchant = "chez mama rose",
                placeId = "my-place-id",
            )
        }

        @Test
        fun `should not ask again an expense that was not a meal`() = runTest(dispatcher) {
            // given
            expenses.toAsk.value = listOf(
                FoodExpense(
                    id = "my-expense-id",
                    amountFcfa = 2500,
                    spentAt = Instant.parse("2026-12-08T09:00:00Z"),
                    merchant = null,
                    kind = FoodExpenseKind.Restaurant,
                    state = FoodExpenseState.Pending,
                    mealId = null,
                ),
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            viewModel.onNotAMeal("my-expense-id")
            advanceUntilIdle()

            // then
            viewModel.uiState.value.question.shouldBeNull()
            expenses.dismissed shouldContainExactly listOf("my-expense-id")
        }
    }

    @Nested
    inner class OnAskSubmit {
        @Test
        fun `should suggest again with the minutes and the foods said`() = runTest(dispatcher) {
            // given
            backgroundScope.launch { viewModel.uiState.collect() }
            viewModel.onAskChange("thon, œufs, 25 min")

            // when
            viewModel.onAskSubmit()
            advanceUntilIdle()

            // then
            suggester.askedMinutes shouldBe 25
            suggester.askedAvailable shouldContainExactly listOf("thon", "œufs")
        }
    }

    @Nested
    inner class OnChoose {
        @Test
        fun `should make the alternative chosen the dish of the day`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru"))
            suggester.suggested.value = Suggestions(
                main = suggestion("my-dish-id-1"),
                alternatives = listOf(suggestion("my-dish-id-2")),
            )
            backgroundScope.launch { viewModel.uiState.collect() }
            advanceUntilIdle()

            // when
            viewModel.onChoose(viewModel.uiState.value.alternatives.single())
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value
            state.suggestion.shouldNotBeNull().dishId shouldBe "my-dish-id-2"
            state.alternatives.map { it.dishId } shouldContainExactly listOf("my-dish-id-1")
        }
    }

    /** Returns the suggestion to cook the dish [dishId] for variety. */
    private fun suggestion(dishId: String) =
        Suggestion(dishId = dishId, kind = SuggestionKind.Cook, reason = SuggestionReason.Variety, minutes = 20)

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
