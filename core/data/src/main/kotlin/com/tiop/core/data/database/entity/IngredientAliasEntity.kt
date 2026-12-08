package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Another name of an ingredient, used to find it from a recipe line or a search, such as « bitter leaf » for ndolé.
 *
 * @property name The other name, in lower case.
 * @property language Language of the name, such as « fr », « en » or « local ».
 * @property ingredientId The ingredient it names.
 */
@Entity(
    tableName = "ingredient_aliases",
    primaryKeys = ["name", "ingredientId"],
    foreignKeys = [
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("ingredientId")],
)
internal data class IngredientAliasEntity(val name: String, val language: String, val ingredientId: String)
