package com.tiop.feature.history.logmeal

import com.tiop.core.data.place.LocationReader
import com.tiop.core.data.place.PlaceRepository
import com.tiop.core.engine.place.Place
import com.tiop.core.engine.place.PlaceRules
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// The places offered for a bought meal: the three nearest.
private const val NEARBY_PLACES = 3

/**
 * « Où ? » of « Enregistrer un repas »: the place a bought meal comes from, among the [places] near where the phone
 * is ([location]), or a new one; [placeId] is chosen at first when the meal is noted from the page of a place.
 */
internal class MealPlaceForm(
    private val places: PlaceRepository,
    private val location: LocationReader,
    private val rules: PlaceRules,
    private val scope: CoroutineScope,
    placeId: String?,
) : MealPlaceActions {
    private val form = MutableStateFlow(
        MealPlace(
            located = false,
            locating = false,
            position = null,
            nearby = emptyList(),
            chosenId = placeId,
            newName = "",
        ),
    )

    /** What « Où ? » shows. */
    val state: StateFlow<MealPlace> = form.asStateFlow()

    init {
        placeId?.let { id ->
            scope.launch {
                places.places.first().firstOrNull { it.id == id }?.let { place ->
                    form.update { it.copy(nearby = listOf(PlaceOption(id = id, name = place.name, minutes = null))) }
                }
            }
        }
    }

    override fun onLocate() {
        form.update { it.copy(located = true, locating = true) }
        scope.launch {
            val position = location.current()
            val known = places.places.first()
            val nearby = position?.let { here ->
                known.sortedBy { rules.walkingMinutes(from = here, to = it.position) }
                    .take(NEARBY_PLACES)
                    .map { PlaceOption(id = it.id, name = it.name, minutes = rules.walkingMinutes(here, it.position)) }
            } ?: known.take(NEARBY_PLACES).map { PlaceOption(id = it.id, name = it.name, minutes = null) }
            form.update {
                it.copy(
                    locating = false,
                    position = position,
                    nearby = nearby,
                    chosenId = position?.let { here -> rules.placeAt(places = known, position = here)?.id },
                )
            }
        }
    }

    override fun onPlaceChosen(placeId: String?) {
        form.update { it.copy(chosenId = placeId) }
    }

    override fun onPlaceNameChange(text: String) {
        form.update { it.copy(newName = text) }
    }

    /**
     * Returns the place the meal was bought at: the one chosen, or a new one created with the name typed at the
     * position read; `null` when neither is known.
     */
    suspend fun placeId(): String? {
        val place = form.value
        return place.chosenId ?: place.position?.let { position ->
            place.newName.trim().takeIf { it.isNotEmpty() }?.let { name ->
                val id = UUID.randomUUID().toString()
                places.save(
                    Place(id = id, name = name, position = position, opensAt = null, closesAt = null, toTry = false),
                )
                id
            }
        }
    }
}
