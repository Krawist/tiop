package com.tiop.feature.places.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.place.LocationReader
import com.tiop.core.data.place.PlaceReader
import com.tiop.core.data.place.PlaceRepository
import com.tiop.core.engine.place.PlaceRules
import com.tiop.core.engine.text.parseTime
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalTime
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

// Navigation keeps the argument of [com.tiop.feature.places.PlaceRoute] under the name of its property.
private const val PLACE_ID_KEY = "placeId"

// The two times of opening hours, such as « 7:00 - 22:00 », « 7h à 22h » or « 18:00 to 2:00 ».
private val HoursSeparator = Regex("""\s*(?:-|–|à|to)\s*""")
private const val HOURS_PARTS = 2

/** « Fiche d'un lieu »: a place, how far it is, its hours, its visits, and the last price of each dish. */
@HiltViewModel
internal class PlaceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    reader: PlaceReader,
    location: LocationReader,
    private val places: PlaceRepository,
    private val rules: PlaceRules,
    private val clock: Clock,
) : ViewModel() {
    private val placeId = checkNotNull(savedStateHandle.get<String>(PLACE_ID_KEY)) { "No place to show" }
    private val me = flow {
        emit(null)
        emit(location.current())
    }

    /** The place; `null` while it loads. */
    val uiState: StateFlow<PlaceDetailUiState?> = combine(reader.summaries, me) { summaries, here ->
        summaries.firstOrNull { it.place.id == placeId }?.let { summary ->
            val month = YearMonth.now(clock)
            PlaceDetailUiState.Shown(
                summary = summary,
                me = here,
                minutes = here?.let { rules.walkingMinutes(from = it, to = summary.place.position) },
                open = rules.isOpen(place = summary.place, time = LocalTime.now(clock)),
                visitsThisMonth = summary.visits.count { YearMonth.from(it.atZone(clock.zone)) == month },
            )
        } ?: PlaceDetailUiState.Missing
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Saves the opening hours the user wrote, such as « 7:00 - 22:00 »; returns whether they are hours. */
    fun saveHours(text: String): Boolean {
        val times = text.trim().split(HoursSeparator)
            .takeIf { it.size == HOURS_PARTS }
            ?.map(::parseTime)
            ?.takeIf { parsed -> parsed.all { it != null } }
            ?.filterNotNull()
        val place = (uiState.value as? PlaceDetailUiState.Shown)?.summary?.place
        val hours = times?.let { place?.copy(opensAt = it[0], closesAt = it[1]) }
        hours?.let { viewModelScope.launch { places.save(it) } }
        return hours != null
    }
}
