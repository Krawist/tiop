package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.tiop.core.engine.model.Preparation

/**
 * One ingredient line of a dish.
 *
 * @property dishId The dish it belongs to.
 * @property position Its place in the recipe, from 0.
 * @property ingredientId The ingredient it was matched to; `null` when unmatched.
 * @property gramsPerPortion Grams in one portion; `null` when unknown.
 * @property preparation Raw or cooked; `null` when the recipe does not say.
 * @property text The line as the recipe wrote it.
 */
@Entity(
    tableName = "dish_ingredients",
    primaryKeys = ["dishId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = DishEntity::class,
            parentColumns = ["id"],
            childColumns = ["dishId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("ingredientId")],
)
internal data class DishIngredientEntity(
    val dishId: String,
    val position: Int,
    val ingredientId: String?,
    val gramsPerPortion: Double?,
    val preparation: Preparation?,
    val text: String,
)
