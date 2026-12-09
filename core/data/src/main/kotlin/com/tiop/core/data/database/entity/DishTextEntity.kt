package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey

/**
 * A recipe in another language than the one it is written in.
 *
 * @property dishId The dish it belongs to.
 * @property language The language, as an ISO 639-1 code such as « fr ».
 * @property name The name of the dish.
 * @property lines The ingredient lines in their order, separated by the unit separator character.
 * @property steps The steps in their order, separated by the unit separator character.
 */
@Entity(
    tableName = "dish_texts",
    primaryKeys = ["dishId", "language"],
    foreignKeys = [
        ForeignKey(
            entity = DishEntity::class,
            parentColumns = ["id"],
            childColumns = ["dishId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class DishTextEntity(
    val dishId: String,
    val language: String,
    val name: String,
    val lines: String,
    val steps: String,
)
