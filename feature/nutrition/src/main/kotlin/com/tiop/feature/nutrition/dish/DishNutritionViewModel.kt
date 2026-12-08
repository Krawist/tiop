package com.tiop.feature.nutrition.dish

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.nutrition.NutrientDetailsReader
import com.tiop.core.data.nutrition.NutritionReader
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.nutrition.NutritionAdviser
import com.tiop.feature.nutrition.NutrientSheetHolder
import com.tiop.feature.nutrition.OpenNutrient
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DISH_ID_KEY = "dishId"
private const val PORTIONS_KEY = "portions"

// The portions the stepper goes through, in usual portions of the user; the small, normal and large meal portions
// are among them.
private val PORTION_STEPS = listOf(0.5, 0.75, 1.0, 1.25, 1.5, 2.0, 2.5, 3.0)

/**
 * The nutrition page of one dish: what the portions chosen bring to today, and what Tiop says of them. Changing the
 * portions here changes nothing that was logged.
 */
@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
internal class DishNutritionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    reader: NutritionReader,
    adviser: NutritionAdviser,
    details: NutrientDetailsReader,
    clock: Clock,
) : ViewModel() {
    // Navigation keeps the arguments of [DishNutritionRoute] under the names of its properties. Read by their keys
    // rather than with `toRoute`, which needs the Android classes that the JVM tests do not have.
    private val dishId = checkNotNull(savedStateHandle.get<String>(DISH_ID_KEY)) { "No dish to show" }
    private val portions = MutableStateFlow(savedStateHandle.get<Double>(PORTIONS_KEY) ?: 1.0)
    private val today = LocalDate.now(clock)
    private val sheets = NutrientSheetHolder(reader = details, date = today, scope = viewModelScope)

    /** The sheet of the nutrient open; `null` when none is. */
    val nutrientSheet: StateFlow<OpenNutrient?> = sheets.sheet

    /** The nutrition page; `null` while it loads. */
    val uiState: StateFlow<DishNutritionUiState?> = portions.flatMapLatest { shown ->
        reader.dish(dishId = dishId, userPortions = shown, date = today).map { report ->
            report?.let {
                DishNutritionUiState.Shown(
                    report = it,
                    portions = shown,
                    advice = adviser.adviceOf(it.nutrition),
                    canLower = PORTION_STEPS.any { step -> step < shown },
                    canRaise = PORTION_STEPS.any { step -> step > shown },
                )
            } ?: DishNutritionUiState.Missing
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Opens the sheet of the [nutrient], or closes the sheet when `null`. */
    fun onOpenNutrient(nutrient: Nutrient?) {
        sheets.open(nutrient)
    }

    /** Shows the step of portions below, if any. */
    fun onFewerPortions() {
        portions.update { current -> PORTION_STEPS.lastOrNull { it < current } ?: current }
    }

    /** Shows the step of portions above, if any. */
    fun onMorePortions() {
        portions.update { current -> PORTION_STEPS.firstOrNull { it > current } ?: current }
    }
}
