package com.tiop.feature.nutrition.day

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
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DATE_KEY = "date"
private const val NUTRIENT_KEY = "nutrient"

/** « Ton bilan du jour »: the meals logged on a day, added up against the needs of that day. */
@HiltViewModel
internal class DaySummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    reader: NutritionReader,
    adviser: NutritionAdviser,
    details: NutrientDetailsReader,
) : ViewModel() {
    // Navigation keeps the argument of [DaySummaryRoute] under the name of its property, as an ISO date.
    private val date = LocalDate.parse(checkNotNull(savedStateHandle.get<String>(DATE_KEY)) { "No day to show" })
    private val sheets = NutrientSheetHolder(reader = details, date = date, scope = viewModelScope).apply {
        // A tip of Aujourd'hui opens the day with the sheet of its nutrient.
        open(Nutrient.entries.firstOrNull { it.name == savedStateHandle.get<String>(NUTRIENT_KEY) })
    }

    /** The summary of the day; `null` while it loads. */
    val uiState: StateFlow<DaySummaryUiState?> = reader.day(date)
        .map { DaySummaryUiState(date = date, report = it, advice = adviser.adviceOf(it.nutrition)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** The sheet of the nutrient open; `null` when none is. */
    val nutrientSheet: StateFlow<OpenNutrient?> = sheets.sheet

    /** Opens the sheet of the [nutrient], or closes the sheet when `null`. */
    fun onOpenNutrient(nutrient: Nutrient?) {
        sheets.open(nutrient)
    }
}
