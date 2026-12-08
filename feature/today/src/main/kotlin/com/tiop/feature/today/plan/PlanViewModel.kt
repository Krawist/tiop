package com.tiop.feature.today.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.meal.Suggester
import com.tiop.core.data.plan.WeekPlanReader
import com.tiop.core.data.share.MenuReader
import com.tiop.core.engine.plan.PlanChoice
import com.tiop.core.engine.plan.PlanKind
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val OTHERS = 3

/** « Plan de la semaine »: the proposal of each day, which the user can change for the days to come. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class PlanViewModel @Inject constructor(
    private val plan: WeekPlanReader,
    suggester: Suggester,
    dishes: DishRepository,
    menus: MenuReader,
    clock: Clock,
) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val choosing = MutableStateFlow<LocalDate?>(null)

    // The other dishes of the day being chosen: the suggestion of that day and its alternatives.
    private val others = choosing.flatMapLatest { date ->
        date?.let { day -> suggester.suggestions(date = day, minutes = null, available = emptyList()) } ?: flowOf(null)
    }

    private val days = plan.plan(today)

    // The next day to cook, with its menu: what « Envoyer le menu » sends.
    private val next = days.map { planned ->
        planned.firstOrNull { it.kind == PlanKind.Cook && !it.date.isBefore(today) && it.dishId != null }
            ?.let { day -> day.dishId?.let { menus.menuOf(dishId = it, days = day.days) }?.let { day.date to it } }
    }

    val uiState: StateFlow<PlanUiState?> =
        combine(combine(days, next, ::Pair), dishes.dishes, choosing, others) { (days, menu), known, open, suggested ->
            val names = known.associate { it.id to it.name }
            PlanUiState(
                days = days.map { day ->
                    PlanDayRow(
                        day = day,
                        dishName = day.dishId?.let { names[it] }.orEmpty(),
                        past = day.kind == PlanKind.Eaten || day.date.isBefore(today),
                    )
                },
                saturdayCoversSunday = days.any {
                    it.date.dayOfWeek == DayOfWeek.SATURDAY && it.kind == PlanKind.Cook && it.days > 1
                },
                choosing = open,
                others = listOfNotNull(suggested?.main).plus(suggested?.alternatives.orEmpty())
                    .take(OTHERS)
                    .mapNotNull { suggestion -> names[suggestion.dishId]?.let { suggestion to it } },
                nextMenu = menu?.second,
                nextMenuDate = menu?.first,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Opens the sheet of the day [date], or closes it when `null`. */
    fun onChoosing(date: LocalDate?) {
        choosing.value = date
    }

    /** Keeps the [choice] of the user for the day being chosen, or Tiop's proposal when `null`. */
    fun onChoose(choice: PlanChoice?) {
        choosing.value?.let { date -> viewModelScope.launch { plan.choose(date = date, choice = choice) } }
        choosing.value = null
    }
}
