package com.tiop.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.meal.LeftoverRepository
import com.tiop.core.data.meal.MealLogger
import com.tiop.core.data.meal.MealRepository
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.meal.PortionSize
import com.tiop.core.engine.week.WeekRemark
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

/** « Historique »: the meals of the week or of the month, day by day, each one changed or deleted from its sheet. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class HistoryViewModel @Inject constructor(
    meals: MealRepository,
    dishes: DishRepository,
    leftovers: LeftoverRepository,
    review: WeekReview,
    private val logger: MealLogger,
    private val clock: Clock,
) : ViewModel(),
    HistoryActions {
    private val period = MutableStateFlow(HistoryPeriod.Week)
    private val editing = MutableStateFlow<MealRow?>(null)

    private val periodMeals = period.flatMapLatest { shown ->
        val start = startOf(shown)
        meals.mealsBetween(
            from = start.atStartOfDay(clock.zone).toInstant(),
            to = LocalDate.now(clock).plusDays(1).atStartOfDay(clock.zone).toInstant(),
        )
    }

    private val shownMeals =
        combine(period, periodMeals, dishes.dishes, leftovers.leftovers) { shown, found, known, left ->
            Triple(shown, found, known.associate { it.id to it.name }) to left
        }

    val uiState: StateFlow<HistoryUiState> =
        combine(shownMeals, review.state, editing) { (meals, left), week, edited ->
            val (shown, found, names) = meals
            HistoryUiState(
                loading = false,
                period = shown,
                start = startOf(shown),
                mealCount = found.size,
                days = daysOf(meals = found, names = names, leftovers = left),
                week = week,
                repeatedDish = (week.remark as? WeekRemark.RepeatedDish)?.let { names[it.dishId] },
                editing = edited,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            HistoryUiState(
                loading = true,
                period = HistoryPeriod.Week,
                start = startOf(HistoryPeriod.Week),
                mealCount = 0,
                days = emptyList(),
                week = null,
                repeatedDish = null,
                editing = null,
            ),
        )

    /** Returns the first day of the [period] that holds today: its Monday, or the first of its month. */
    private fun startOf(period: HistoryPeriod): LocalDate {
        val today = LocalDate.now(clock)
        return when (period) {
            HistoryPeriod.Week -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            HistoryPeriod.Month -> today.withDayOfMonth(1)
        }
    }

    /**
     * Reads the [meals] and returns them by day, the latest first, with the [names] of their dishes and, on the last
     * meal cooked at home of a dish, what is left of it in [leftovers].
     */
    private fun daysOf(meals: List<MealLog>, names: Map<String, String>, leftovers: List<Leftover>): List<MealDay> {
        val leftByDish = leftovers.associate { it.dishId to it.portions }
        val latest = meals.sortedByDescending { it.eatenAt }
        val lastCooked = latest.filter { it.origin == MealOrigin.Cooked }.distinctBy { it.dishId }.map { it.id }.toSet()
        return latest
            .map { meal ->
                MealRow(
                    meal = meal,
                    date = meal.eatenAt.atZone(clock.zone).toLocalDate(),
                    dishName = names[meal.dishId],
                    leftoverPortions = leftByDish[meal.dishId]?.takeIf { meal.id in lastCooked },
                )
            }
            .groupBy { it.date }
            .map { (date, rows) -> MealDay(date = date, meals = rows) }
    }

    override fun onPeriodSelected(period: HistoryPeriod) {
        this.period.value = period
    }

    override fun onEdit(row: MealRow?) {
        editing.value = row
    }

    override fun onResize(size: PortionSize) {
        editing.value?.let { row ->
            viewModelScope.launch { logger.resize(meal = row.meal, size = size) }
            editing.update { it?.copy(meal = row.meal.copy(portions = size.factor)) }
        }
    }

    override fun onDelete() {
        editing.value?.let { row ->
            viewModelScope.launch { logger.delete(row.meal) }
            editing.value = null
        }
    }
}
