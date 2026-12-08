package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Where a recipe comes from.
 *
 * @property dishId The dish it belongs to.
 * @property position 0 for the primary origin, then the merged ones.
 * @property source The source, such as « themealdb ».
 * @property externalId Its identifier in the source.
 * @property url Its page.
 * @property licence Its licence; `null` when none applies.
 * @property attribution The line that credits its authors.
 * @property revision Version of the page it was read from; `null` when the source has none.
 */
@Entity(
    tableName = "recipe_origins",
    primaryKeys = ["dishId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = DishEntity::class,
            parentColumns = ["id"],
            childColumns = ["dishId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("source", "externalId")],
)
internal data class RecipeOriginEntity(
    val dishId: String,
    val position: Int,
    val source: String,
    val externalId: String,
    val url: String,
    val licence: String?,
    val attribution: String,
    val revision: String?,
)
