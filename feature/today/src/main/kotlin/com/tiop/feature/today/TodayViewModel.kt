package com.tiop.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.cauri.CauriStatus
import com.tiop.core.data.cauri.PendingExpense
import com.tiop.core.data.meal.Suggester
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.place.PlaceSummary
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.expense.FoodExpense
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Dish
import com.tiop.core.engine.suggest.Suggestion
import com.tiop.core.engine.suggest.Suggestions
import com.tiop.core.engine.text.searchKey
import com.tiop.core.engine.week.DayBalance
import com.tiop.core.engine.week.JudgedMeal
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DAYS_PER_WEEK = 7L

// « 25 min » or « 25 minutes » in what the user says gives the time they have.
private val Minutes = Regex("""(\d+)\s*min""", RegexOption.IGNORE_CASE)

/**
 * « Aujourd'hui »: the dish of the day and its alternatives, from what the user has when they say it, the meal of the
 * day, the leftovers, the week, the quick dishes, the places nearby and a tip.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class TodayViewModel @Inject constructor(
    preferences: UserPreferencesRepository,
    review: WeekReview,
    suggester: Suggester,
    private val stores: TodayStores,
    private val rules: TodayRules,
    clock: Clock,
) : ViewModel(),
    TodayActions {
    private val today = LocalDate.now(clock)
    private val said = MutableStateFlow(Said(minutes = null, foods = emptyList()))
    private val chosen = MutableStateFlow<String?>(null)
    private val sheet = MutableStateFlow(Sheet(open = false, ask = ""))
    private val panels = TodayPanelsReader(
        stores = stores,
        rules = rules,
        preferences = preferences,
        review = review,
        today = today,
    )

    private val suggestions = said.flatMapLatest {
        suggester.suggestions(date = today, minutes = it.minutes, available = it.foods)
    }

    private val known = combine(stores.dishes.dishes, stores.leftovers.leftovers, stores.places.summaries) {
            found,
            left,
            places,
        ->
        val dishes = found.associateBy { it.id }
        Known(
            dishes = dishes,
            leftovers = left.filterNot { it.goodUntil.isBefore(today) }
                .sortedBy { it.goodUntil }
                .map {
                    LeftoverLine(
                        name = dishes[it.dishId]?.name.orEmpty(),
                        portions = it.portions,
                        goodUntil = it.goodUntil,
                    )
                },
            places = places,
        )
    }

    // The oldest expense of Cauri to ask about, and whether « J'y vais » reaches Cauri.
    private val cauri = combine(stores.expenses.toAsk, stores.cauri.status, known) { asked, status, found ->
        asked.firstOrNull()?.let { questionOf(expense = it, places = found.places) } to
            (status == CauriStatus.Connected)
    }

    private val controls = combine(chosen, sheet, cauri) { pick, open, link ->
        Controls(chosen = pick, sheet = open, question = link.first, cauriConnected = link.second)
    }

    // The nutrients of the dish of the day, with the other parts of the page.
    private val extras = combine(
        panels.panels,
        panels.highlightsOf(combine(suggestions, chosen) { found, pick -> mainOf(found, pick)?.dishId }),
    ) { shown, highlights -> shown to highlights }

    private val week =
        combine(review.state, review.judgedMeals(DAYS_PER_WEEK), preferences.firstName) { state, meals, name ->
            Triple(state, meals, name)
        }

    val uiState: StateFlow<TodayUiState> =
        combine(week, suggestions, known, controls, extras) { (state, meals, name), found, shown, control, more ->
            val main = mainOf(found, control.chosen)
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val eaten = meals.filter { it.date == today && it.origin != MealOrigin.Snack }
            TodayUiState(
                loading = false,
                date = today,
                firstName = name,
                week = state,
                days = daysOf(meals = meals, monday = monday),
                mealsThisWeek = meals.count { !it.date.isBefore(monday) && !it.date.isAfter(today) },
                mealsToday = eaten.size,
                leftovers = shown.leftovers,
                eatenToday = eaten.lastOrNull()?.let { shown.dishes[it.dishId]?.name },
                suggestion = main?.let { shownOf(suggestion = it, known = shown) },
                highlights = more.second,
                alternatives = (listOfNotNull(found?.main) + found?.alternatives.orEmpty())
                    .filter { it != main }
                    .take(ALTERNATIVES)
                    .map { shownOf(suggestion = it, known = shown) },
                choosing = control.sheet.open,
                ask = control.sheet.ask,
                question = control.question,
                cauriConnected = control.cauriConnected,
                panels = more.first,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), loadingState(today))

    /** Returns how balanced each day of the week from [monday] was, from its [meals]. */
    private fun daysOf(meals: List<JudgedMeal>, monday: LocalDate): List<DayBalance> =
        (0L until DAYS_PER_WEEK).map { rules.judge.balanceOf(meals = meals, day = monday.plusDays(it)) }

    /**
     * Returns the [suggestion] as « Aujourd'hui » shows it, with the name and the photo of its dish and the place to
     * buy it from what is [known].
     */
    private fun shownOf(suggestion: Suggestion, known: Known) = SuggestedDish(
        dishId = suggestion.dishId,
        name = known.dishes[suggestion.dishId]?.name.orEmpty(),
        kind = suggestion.kind,
        reason = suggestion.reason,
        minutes = suggestion.minutes,
        buy = suggestion.buy?.let { option ->
            known.places.firstOrNull { it.place.id == option.placeId }?.let {
                BuyPlace(place = it.place, priceFcfa = option.priceFcfa, visits = it.visits.size)
            }
        },
        photoUrl = known.dishes[suggestion.dishId]?.photoUrl,
    )

    /** Returns the « C'était quoi ? » of the [expense], with the place of [places] that bears its name, if any. */
    private fun questionOf(expense: FoodExpense, places: Collection<PlaceSummary>) = ExpenseQuestion(
        expenseId = expense.id,
        amountFcfa = expense.amountFcfa,
        spentAt = expense.spentAt,
        merchant = expense.merchant,
        placeId = expense.merchant?.let { merchant ->
            places.firstOrNull { searchKey(it.place.name) == searchKey(merchant) }?.place?.id
        },
    )

    override fun onChoosing(open: Boolean) {
        sheet.update { it.copy(open = open) }
    }

    override fun onChoose(dish: SuggestedDish) {
        chosen.value = dish.dishId
        sheet.update { it.copy(open = false) }
    }

    override fun onAskChange(text: String) {
        sheet.update { it.copy(ask = text) }
    }

    override fun onAskSubmit() {
        val text = sheet.value.ask
        val minutes = Minutes.find(text)?.groupValues?.get(1)?.toIntOrNull()
        val foods = Minutes.replace(text, " ")
            .split(',', ';', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        said.value = Said(minutes = minutes, foods = foods)
        chosen.value = null
        sheet.update { it.copy(open = false) }
    }

    override fun onGo(dish: SuggestedDish) {
        dish.buy?.let { buy ->
            viewModelScope.launch {
                stores.cauri.sendPendingExpense(
                    PendingExpense(
                        // The same all day for the dish, so a second tap replaces the first expense in Cauri.
                        reference = "tiop-buy-$today-${dish.dishId}",
                        amountFcfa = buy.priceFcfa,
                        merchant = buy.place.name,
                        latitude = buy.place.position.latitude,
                        longitude = buy.place.position.longitude,
                        note = dish.name,
                    ),
                )
            }
        }
    }

    override fun onNotAMeal(expenseId: String) {
        viewModelScope.launch { stores.expenses.dismiss(expenseId) }
    }

    /**
     * What the screen knows besides the suggestion.
     *
     * @property dishes Each dish, by dish ID.
     * @property leftovers The leftovers still good, the first to spoil first.
     * @property places The places to eat with what the user bought there.
     */
    private data class Known(
        val dishes: Map<String, Dish>,
        val leftovers: List<LeftoverLine>,
        val places: List<PlaceSummary>,
    )

    /**
     * What the user said they have.
     *
     * @property minutes The time to cook; `null` when not said.
     * @property foods The foods named.
     */
    private data class Said(val minutes: Int?, val foods: List<String>)

    /**
     * The sheet « Autre chose ».
     *
     * @property open Whether it shows.
     * @property ask What the user types in it.
     */
    private data class Sheet(val open: Boolean, val ask: String)

    /**
     * What the user chose on the screen, and what Cauri asks.
     *
     * @property chosen The dish of an alternative chosen; `null` for the suggestion.
     * @property sheet The sheet « Autre chose ».
     * @property question The expense of Cauri to ask about; `null` for none.
     * @property cauriConnected Whether « J'y vais » reaches Cauri.
     */
    private data class Controls(
        val chosen: String?,
        val sheet: Sheet,
        val question: ExpenseQuestion?,
        val cauriConnected: Boolean,
    )

    private companion object {
        const val ALTERNATIVES = 3
    }
}

/** Returns the suggestion of [found] whose dish was [chosen] among the alternatives, else the main one. */
private fun mainOf(found: Suggestions?, chosen: String?): Suggestion? =
    (listOfNotNull(found?.main) + found?.alternatives.orEmpty()).firstOrNull { it.dishId == chosen } ?: found?.main

/** Returns the state of « Aujourd'hui » on [today] while it is read. */
private fun loadingState(today: LocalDate) = TodayUiState(
    loading = true,
    date = today,
    firstName = null,
    week = null,
    days = emptyList(),
    mealsThisWeek = 0,
    mealsToday = 0,
    leftovers = emptyList(),
    eatenToday = null,
    suggestion = null,
    highlights = emptyList(),
    alternatives = emptyList(),
    choosing = false,
    ask = "",
    question = null,
    cauriConnected = false,
    panels = TodayPanels(quick = emptyList(), nearby = emptyList(), tip = null, energyToday = null),
)
