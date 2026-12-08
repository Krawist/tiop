package com.tiop.core.engine.place

import java.time.LocalTime

/**
 * A place where the user buys meals, such as a braiseur or a tourne-dos.
 *
 * @property id Stable identifier.
 * @property name Its name, as the user gave it.
 * @property position Where it is.
 * @property opensAt When it opens each day; `null` when unknown.
 * @property closesAt When it closes each day, after midnight when before [opensAt]; `null` when unknown.
 * @property toTry Whether the user has not eaten there yet and wants to.
 */
data class Place(
    val id: String,
    val name: String,
    val position: GeoPoint,
    val opensAt: LocalTime?,
    val closesAt: LocalTime?,
    val toTry: Boolean,
)
