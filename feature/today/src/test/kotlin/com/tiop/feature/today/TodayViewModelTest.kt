package com.tiop.feature.today

import com.tiop.core.data.catalogue.FakeDishRepository
import com.tiop.core.data.cauri.FakeCauriExpenses
import com.tiop.core.data.cauri.FakeCauriLink
import com.tiop.core.data.cauri.PendingExpense
import com.tiop.core.data.meal.FakeLeftoverRepository
import com.tiop.core.data.meal.FakeSuggester
import com.tiop.core.data.meal.FakeWeekReview
import com.tiop.core.data.nutrition.DayReport
import com.tiop.core.data.nutrition.DishReport
import com.tiop.core.data.nutrition.FakeNutritionReader
import com.tiop.core.data.pantry.FakeQuickDishReader
import com.tiop.core.data.place.FakeLocationReader
import com.tiop.core.data.place.FakePlaceReader
import com.tiop.core.data.place.PlaceSummary
import com.tiop.core.data.place.PricedDish
import com.tiop.core.data.preferences.FakeUserPreferencesRepository
import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.expense.FoodExpenseKind
import com.tiop.core.engine.expense.FoodExpenseState
import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.Recipe
import com.tiop.core.engine.nutrition.NutrientHighlight
import com.tiop.core.engine.nutrition.NutrientHighlightsImpl
import com.tiop.core.engine.nutrition.PortionNutrition
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.Place
import com.tiop.core.engine.place.PlaceRulesImpl
import com.tiop.core.engine.suggest.Suggestion
import com.tiop.core.engine.suggest.SuggestionKind
import com.tiop.core.engine.suggest.SuggestionReason
import com.tiop.core.engine.suggest.Suggestions
import com.tiop.core.engine.tip.NutritionTip
import com.tiop.core.engine.tip.TipRulesImpl
import com.tiop.core.engine.week.DayBalance
import com.tiop.core.engine.week.JudgedMeal
import com.tiop.core.engine.week.MealBalance
import com.tiop.core.engine.week.WeekJudgeImpl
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
    private val preferences = FakeUserPreferencesRepository()
    private val leftovers = FakeLeftoverRepository()
    private val nutrition = FakeNutritionReader()
    private val quick = FakeQuickDishReader()
    private val location = FakeLocationReader()
    private lateinit var viewModel: TodayViewModel

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        // 2026-12-08 is a Tuesday.
        viewModel = TodayViewModel(
            preferences = preferences,
            review = review,
            suggester = suggester,
            stores = TodayStores(
                dishes = dishes,
                leftovers = leftovers,
                places = places,
                expenses = expenses,
                cauri = cauri,
                readers = TodayReaders(nutrition = nutrition, quick = quick, location = location),
            ),
            rules = TodayRules(
                judge = WeekJudgeImpl(),
                highlights = NutrientHighlightsImpl(),
                places = PlaceRulesImpl(),
                tips = TipRulesImpl(),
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
        fun `should show the nutrients that stand out in the dish suggested`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id", name = "Ndolé"))
            suggester.suggested.value = Suggestions(main = suggestion("my-dish-id"), alternatives = emptyList())
            nutrition.dishReport.value = DishReport(
                name = "Ndolé",
                goal = NutritionGoal.Maintain,
                sportDay = false,
                nutrition = PortionNutrition(
                    amounts = emptyMap(),
                    zones = emptyMap(),
                    statuses = mapOf(
                        Nutrient.Protein to NutrientStatus.Good,
                        Nutrient.Fibre to NutrientStatus.NotEnough,
                    ),
                ),
                known = true,
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.highlights shouldContainExactly listOf(
                NutrientHighlight(nutrient = Nutrient.Protein, status = NutrientStatus.Good),
                NutrientHighlight(nutrient = Nutrient.Fibre, status = NutrientStatus.NotEnough),
            )
        }

        @Test
        fun `should show the leftovers still good, the first to spoil first`() = runTest(dispatcher) {
            // given
            dishes.saveRecipe(recipe(id = "my-dish-id-1", name = "Ndolé"))
            dishes.saveRecipe(recipe(id = "my-dish-id-2", name = "Eru"))
            dishes.saveRecipe(recipe(id = "my-dish-id-3", name = "Koki"))
            leftovers.save(Leftover(dishId = "my-dish-id-1", portions = 1.0, goodUntil = LocalDate.parse("2026-12-10")))
            leftovers.save(Leftover(dishId = "my-dish-id-2", portions = 2.0, goodUntil = LocalDate.parse("2026-12-08")))
            leftovers.save(Leftover(dishId = "my-dish-id-3", portions = 1.0, goodUntil = LocalDate.parse("2026-12-07")))
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.leftovers shouldContainExactly listOf(
                LeftoverLine(name = "Eru", portions = 2.0, goodUntil = LocalDate.parse("2026-12-08")),
                LeftoverLine(name = "Ndolé", portions = 1.0, goodUntil = LocalDate.parse("2026-12-10")),
            )
        }

        @Test
        fun `should show the dish of the nearest place first`() = runTest(dispatcher) {
            // given
            location.position = GeoPoint(latitude = 3.87, longitude = 11.52)
            places.summaries.value = listOf(
                PlaceSummary(
                    place = Place(
                        id = "my-place-id-1",
                        name = "Le coin d'Eru",
                        position = GeoPoint(latitude = 3.90, longitude = 11.52),
                        opensAt = null,
                        closesAt = null,
                        toTry = false,
                    ),
                    dishes = listOf(
                        PricedDish(
                            dishId = "my-dish-id-1",
                            name = "Eru",
                            priceFcfa = 1500,
                            date = LocalDate.parse("2026-12-01"),
                        ),
                    ),
                    visits = emptyList(),
                ),
                PlaceSummary(
                    place = Place(
                        id = "my-place-id-2",
                        name = "Chez Mama Rose",
                        position = GeoPoint(latitude = 3.871, longitude = 11.52),
                        opensAt = null,
                        closesAt = null,
                        toTry = false,
                    ),
                    dishes = listOf(
                        PricedDish(
                            dishId = "my-dish-id-2",
                            name = "Poisson braisé",
                            priceFcfa = 2000,
                            date = LocalDate.parse("2026-12-01"),
                        ),
                    ),
                    visits = emptyList(),
                ),
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.panels.nearby.map { it.placeName } shouldContainExactly
                listOf("Chez Mama Rose", "Le coin d'Eru")
        }

        @Test
        fun `should show a tip other than the last one and remember it`() = runTest(dispatcher) {
            // given
            preferences.lastTip.value = NutritionTip.GreensIron
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            viewModel.uiState.value.panels.tip shouldBe NutritionTip.GreensFibre
            preferences.lastTip.value shouldBe NutritionTip.GreensFibre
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
            viewModel.uiState.value.days shouldContainExactly listOf(DayBalance.Balanced) + List(6) { DayBalance.Empty }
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
            nutrition.dayReport.value = DayReport(
                meals = emptyList(),
                goal = NutritionGoal.Maintain,
                sportDay = false,
                nutrition = PortionNutrition(
                    amounts = mapOf(Nutrient.Energy to 850.0),
                    zones = emptyMap(),
                    statuses = emptyMap(),
                ),
                sentAt = null,
            )
            backgroundScope.launch { viewModel.uiState.collect() }

            // when
            advanceUntilIdle()

            // then
            val state = viewModel.uiState.value
            state.eatenToday shouldBe "Eru"
            state.mealsToday shouldBe 1
            state.panels.energyToday shouldBe 850.0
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
                    photoUrl = null,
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
