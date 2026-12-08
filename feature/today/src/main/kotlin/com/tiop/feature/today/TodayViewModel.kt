package com.tiop.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.meal.LeftoverRepository
import com.tiop.core.data.meal.Suggester
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.design.component.WeekDayState
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.suggest.Suggestion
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

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DAYS_PER_WEEK = 7L

// « 25 min » or « 25 minutes » in what the user says gives the time they have.
private val Minutes = Regex("""(\d+)\s*min""", RegexOption.IGNORE_CASE)

/**
 * « Aujourd'hui »: the dish of the day and its alternatives, from what the user has when they say it, and the week:
 * its days, the green vegetables, the protein and the leftovers.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class TodayViewModel @Inject constructor(
    preferences: UserPreferencesRepository,
    review: WeekReview,
    suggester: Suggester,
    dishes: DishRepository,
    leftovers: LeftoverRepository,
    private val clock: Clock,
) : ViewModel(),
    TodayActions {
    private val today = LocalDate.now(clock)
    private val said = MutableStateFlow(Said(minutes = null, foods = emptyList()))
    private val chosen = MutableStateFlow<String?>(null)
    private val sheet = MutableStateFlow(Sheet(open = false, ask = ""))

    private val suggestions = said.flatMapLatest {
        suggester.suggestions(date = today, minutes = it.minutes, available = it.foods)
    }

    private val known = combine(dishes.dishes, leftovers.leftovers) { found, left ->
        val names = found.associate { it.id to it.name }
        names to left.filterNot { it.goodUntil.isBefore(today) }
            .map { LeftoverLine(name = names[it.dishId].orEmpty(), portions = it.portions) }
    }

    private val week =
        combine(review.state, review.judgedMeals(DAYS_PER_WEEK), preferences.firstName) { state, meals, name ->
            Triple(state, meals, name)
        }

    val uiState: StateFlow<TodayUiState> =
        combine(week, suggestions, known, chosen, sheet) { (state, meals, name), found, (names, left), pick, open ->
            val all = listOfNotNull(found?.main) + found?.alternatives.orEmpty()
            val main = all.firstOrNull { it.dishId == pick } ?: found?.main
            TodayUiState(
                loading = false,
                date = today,
                firstName = name,
                week = state,
                days = daysOf(meals),
                leftovers = left,
                eatenToday = meals.lastOrNull { it.date == today && it.origin != MealOrigin.Snack }
                    ?.let { names[it.dishId] },
                suggestion = main?.let { shownOf(suggestion = it, names = names) },
                alternatives = all.filter {
                    it != main
                }.take(ALTERNATIVES).map { shownOf(suggestion = it, names = names) },
                choosing = open.open,
                ask = open.ask,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            TodayUiState(
                loading = true,
                date = today,
                firstName = null,
                week = null,
                days = emptyList(),
                leftovers = emptyList(),
                eatenToday = null,
                suggestion = null,
                alternatives = emptyList(),
                choosing = false,
                ask = "",
            ),
        )

    /** Returns how each day of this week shows, Monday first, from its [meals]: balanced, past, today or to come. */
    private fun daysOf(meals: List<JudgedMeal>): List<WeekDayState> {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return (0L until DAYS_PER_WEEK).map { monday.plusDays(it) }.map { day ->
            // A balanced day had a main meal with green vegetables and protein.
            val balanced = meals.any {
                it.date == day && it.origin != MealOrigin.Snack && it.balance.green && it.balance.protein
            }
            when {
                day == today -> WeekDayState.Today
                day.isAfter(today) -> WeekDayState.Coming
                balanced -> WeekDayState.Balanced
                else -> WeekDayState.Past
            }
        }
    }

    /** Returns the [suggestion] as « Aujourd'hui » shows it, with the name of its dish from [names]. */
    private fun shownOf(suggestion: Suggestion, names: Map<String, String>) = SuggestedDish(
        dishId = suggestion.dishId,
        name = names[suggestion.dishId].orEmpty(),
        kind = suggestion.kind,
        reason = suggestion.reason,
        minutes = suggestion.minutes,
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

    private companion object {
        const val ALTERNATIVES = 3
    }
}
