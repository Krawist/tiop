package com.tiop.core.sources.share

import kotlinx.serialization.Serializable

/**
 * A place to eat in a Tiop file.
 *
 * @property name Its name.
 * @property latitude Where it is.
 * @property longitude Where it is.
 * @property opensAt When it opens, such as « 07:00 »; `null` when unknown.
 * @property closesAt When it closes, such as « 22:00 »; `null` when unknown.
 */
@Serializable
data class SharedPlace(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val opensAt: String?,
    val closesAt: String?,
)
