package com.tiop.core.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.tiop.core.engine.model.Preparation

/**
 * A food one user never wants in a dish.
 *
 * @property id The ingredient and the preparation, such as « fao-02_001:Raw » or « fao-02_001:any ».
 * @property userId Identifier of the user.
 * @property ingredientId The excluded ingredient.
 * @property preparation The only preparation excluded; `null` for every form.
 * @property groupName The food the user chose, which gathers its variants; empty for the rows saved before it existed.
 */
@Entity(
    tableName = "exclusions",
    foreignKeys = [
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("ingredientId"), Index("userId")],
)
internal data class ExclusionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val ingredientId: String,
    val preparation: Preparation?,
    @ColumnInfo(defaultValue = "") val groupName: String,
)
