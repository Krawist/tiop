package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A collection of recipes of one user.
 *
 * @property id Its identifier.
 * @property userId Identifier of the user.
 * @property name Its name.
 */
@Entity(tableName = "collections")
internal data class CollectionEntity(@PrimaryKey val id: String, val userId: String, val name: String)
