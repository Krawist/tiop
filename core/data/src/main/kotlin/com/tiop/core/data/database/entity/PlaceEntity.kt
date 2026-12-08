package com.tiop.core.data.database.entity

import androidx.room.Entity

/**
 * A place where one user buys meals.
 *
 * @property userId Identifier of the user.
 * @property id Stable identifier.
 * @property name Its name.
 * @property latitude Degrees north.
 * @property longitude Degrees east.
 * @property opensAt When it opens, in minutes after midnight; `null` when unknown.
 * @property closesAt When it closes, in minutes after midnight; `null` when unknown.
 * @property toTry Whether the user wants to try it.
 */
@Entity(tableName = "places", primaryKeys = ["userId", "id"])
internal data class PlaceEntity(
    val userId: String,
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val opensAt: Int?,
    val closesAt: Int?,
    val toTry: Boolean,
)
