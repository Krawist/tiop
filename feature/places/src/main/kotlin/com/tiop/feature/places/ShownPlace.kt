package com.tiop.feature.places

import com.tiop.core.engine.place.GeoPoint

/**
 * A place as « Carte » lists it.
 *
 * @property number Its number, on its pin and in the list.
 * @property id The place.
 * @property name Its name.
 * @property position Where it is.
 * @property toTry Whether the user wants to try it.
 * @property dishes The names of the last dishes bought there, at most two.
 * @property priceFcfa What a meal there usually costs, in CFA francs; `null` without a price.
 * @property minutes How many minutes away it is on foot; `null` when the user's position is unknown.
 * @property open Whether it is open now; `null` when its hours are unknown.
 */
internal data class ShownPlace(
    val number: Int,
    val id: String,
    val name: String,
    val position: GeoPoint,
    val toTry: Boolean,
    val dishes: List<String>,
    val priceFcfa: Int?,
    val minutes: Int?,
    val open: Boolean?,
)
