package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * A dish of a collection.
 *
 * @property collectionId The collection.
 * @property dishId The dish.
 */
@Entity(
    tableName = "collection_dishes",
    primaryKeys = ["collectionId", "dishId"],
    foreignKeys = [
        ForeignKey(
            entity = CollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("dishId")],
)
internal data class CollectionDishEntity(val collectionId: String, val dishId: String)
