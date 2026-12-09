package com.tiop.feature.places.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.place.LocationReader
import com.tiop.core.data.place.PlaceRepository
import com.tiop.core.engine.place.Place
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** « Ajouter un lieu »: a place named by the user, where the phone is now, kept as a place to try. */
@HiltViewModel
internal class AddPlaceViewModel @Inject constructor(
    private val places: PlaceRepository,
    private val location: LocationReader,
) : ViewModel() {
    private val state = MutableStateFlow(AddPlaceUiState(name = "", saving = false, noPosition = false, addedId = null))

    val uiState: StateFlow<AddPlaceUiState> = state.asStateFlow()

    /** Keeps the name the user types. */
    fun onNameChange(text: String) {
        state.update { it.copy(name = text, noPosition = false) }
    }

    /** « Ajouter le lieu où je suis »: reads where the phone is and saves the place there, unless it cannot tell. */
    fun onAdd() {
        val name = state.value.name.trim()
        if (name.isNotEmpty()) {
            state.update { it.copy(saving = true, noPosition = false) }
            viewModelScope.launch {
                val id = location.current()?.let { position ->
                    UUID.randomUUID().toString().also { id ->
                        places.save(
                            Place(
                                id = id,
                                name = name,
                                position = position,
                                opensAt = null,
                                closesAt = null,
                                toTry = true,
                            ),
                        )
                    }
                }
                state.update { it.copy(saving = false, noPosition = id == null, addedId = id) }
            }
        }
    }
}
