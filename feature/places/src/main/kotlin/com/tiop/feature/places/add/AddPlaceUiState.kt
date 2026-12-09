package com.tiop.feature.places.add

/**
 * What « Ajouter un lieu » shows.
 *
 * @property name The name the user typed.
 * @property saving Whether Tiop is reading where the phone is and saving the place.
 * @property noPosition Whether the last try could not tell where the phone is.
 * @property addedId The place just added; `null` before.
 */
internal data class AddPlaceUiState(
    val name: String,
    val saving: Boolean,
    val noPosition: Boolean,
    val addedId: String?,
)
