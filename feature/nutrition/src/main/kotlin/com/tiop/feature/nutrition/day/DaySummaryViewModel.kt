package com.tiop.feature.nutrition.day

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.nutrition.NutritionReader
import com.tiop.core.engine.nutrition.NutritionAdviser
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DATE_KEY = "date"

/** « Ton bilan du jour »: the meals logged on a day, added up against the needs of that day. */
@HiltViewModel
internal class DaySummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    reader: NutritionReader,
    adviser: NutritionAdviser,
) : ViewModel() {
    // Navigation keeps the argument of [DaySummaryRoute] under the name of its property, as an ISO date.
    private val date = LocalDate.parse(checkNotNull(savedStateHandle.get<String>(DATE_KEY)) { "No day to show" })

    /** The summary of the day; `null` while it loads. */
    val uiState: StateFlow<DaySummaryUiState?> = reader.day(date)
        .map { DaySummaryUiState(date = date, report = it, advice = adviser.adviceOf(it.nutrition)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)
}
