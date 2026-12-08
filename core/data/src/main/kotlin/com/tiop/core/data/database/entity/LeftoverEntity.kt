package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import java.time.LocalDate

/**
 * What is left of a dish one user cooked.
 *
 * @property userId Identifier of the user.
 * @property dishId The dish.
 * @property portions How many usual portions are left.
 * @property goodUntil The last day it can be eaten.
 */
@Entity(
    tableName = "leftovers",
    primaryKeys = ["userId", "dishId"],
    foreignKeys = [
        ForeignKey(
            entity = DishEntity::class,
            parentColumns = ["id"],
            childColumns = ["dishId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("dishId")],
)
internal data class LeftoverEntity(
    val userId: String,
    val dishId: String,
    val portions: Double,
    val goodUntil: LocalDate,
)
