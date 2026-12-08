package com.tiop.feature.places

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.place.LocationReader
import com.tiop.core.data.place.PlaceReader
import com.tiop.core.data.place.PlaceSummary
import com.tiop.core.data.share.SharedFiles
import com.tiop.core.engine.place.GeoPoint
import com.tiop.core.engine.place.PlaceRules
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val NEAR_MINUTES = 10
private const val SHOWN_DISHES = 2

/**
 * « Carte »: the places where the user buys meals, the nearest first, with how far they are on foot, whether they
 * are open, and what they sell for how much. The position is read only if the user allowed it before.
 */
@HiltViewModel
internal class PlacesViewModel @Inject constructor(
    reader: PlaceReader,
    location: LocationReader,
    private val rules: PlaceRules,
    private val clock: Clock,
    private val files: SharedFiles,
) : ViewModel() {
    private val filters = MutableStateFlow(emptySet<PlaceFilter>())
    private val me = flow {
        emit(null)
        emit(location.current())
    }

    /** « Carte »; loading until the places are read. */
    val uiState: StateFlow<PlacesUiState> = combine(reader.summaries, me, filters) { summaries, here, chosen ->
        val now = LocalTime.now(clock)
        val shown = summaries
            .map { shownOf(summary = it, here = here, now = now) }
            .sortedWith(compareBy<ShownPlace, Int?>(nullsLast()) { it.minutes }.thenBy { it.name })
            .filter { place -> chosen.all { it.keeps(place) } }
            .mapIndexed { index, place -> place.copy(number = index + 1) }
        PlacesUiState(loading = false, me = here, places = shown, hasPlaces = summaries.isNotEmpty(), filters = chosen)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        PlacesUiState(loading = true, me = null, places = emptyList(), hasPlaces = false, filters = emptySet()),
    )

    /** Turns the [filter] on, or off when it was on. */
    /** Returns the text of the Tiop file of every place the user saved, for a friend. */
    suspend fun placesFile(): String = files.ofPlaces()

    fun onFilter(filter: PlaceFilter) {
        filters.update { if (filter in it) it - filter else it + filter }
    }

    /** Reads the [summary] of a place and creates its line in the list, as seen from [here] at [now]. */
    private fun shownOf(summary: PlaceSummary, here: GeoPoint?, now: LocalTime) = ShownPlace(
        number = 0,
        id = summary.place.id,
        name = summary.place.name,
        position = summary.place.position,
        toTry = summary.place.toTry,
        dishes = summary.dishes.take(SHOWN_DISHES).map { it.name },
        priceFcfa = summary.dishes.map { it.priceFcfa }.sorted().takeIf { it.isNotEmpty() }?.let { it[it.size / 2] },
        minutes = here?.let { rules.walkingMinutes(from = it, to = summary.place.position) },
        open = rules.isOpen(place = summary.place, time = now),
    )
}

/** Returns whether this filter keeps the [place]. */
private fun PlaceFilter.keeps(place: ShownPlace): Boolean = when (this) {
    PlaceFilter.Open -> place.open != false
    PlaceFilter.Near -> place.minutes?.let { it <= NEAR_MINUTES } ?: false
    PlaceFilter.ToTry -> place.toTry
}
