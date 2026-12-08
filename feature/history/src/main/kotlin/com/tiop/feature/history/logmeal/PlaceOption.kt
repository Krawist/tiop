package com.tiop.feature.history.logmeal

/**
 * A place offered for a bought meal.
 *
 * @property id The place.
 * @property name Its name.
 * @property minutes How many minutes away it is on foot; `null` when the position is unknown.
 */
internal data class PlaceOption(val id: String, val name: String, val minutes: Int?)
