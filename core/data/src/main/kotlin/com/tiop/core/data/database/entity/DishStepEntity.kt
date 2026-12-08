package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey

/**
 * One step of a recipe.
 *
 * @property dishId The dish it belongs to.
 * @property position Its place in the recipe, from 0.
 * @property text What to do.
 * @property durationSeconds How long it lasts; `null` when it has no duration.
 */
@Entity(
    tableName = "dish_steps",
    primaryKeys = ["dishId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = DishEntity::class,
            parentColumns = ["id"],
            childColumns = ["dishId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class DishStepEntity(val dishId: String, val position: Int, val text: String, val durationSeconds: Int?)
