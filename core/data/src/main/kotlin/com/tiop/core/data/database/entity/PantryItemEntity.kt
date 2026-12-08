package com.tiop.core.data.database.entity

import androidx.room.Entity

/**
 * A food of one user's « Ton frigo ».
 *
 * @property userId Identifier of the user.
 * @property ingredientId The ingredient of the food table it is.
 * @property label How the user calls it.
 * @property present Whether it is there now.
 */
@Entity(tableName = "pantry_items", primaryKeys = ["userId", "ingredientId"])
internal data class PantryItemEntity(
    val userId: String,
    val ingredientId: String,
    val label: String,
    val present: Boolean,
)
