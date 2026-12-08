package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.tiop.core.engine.meal.MealOrigin
import java.time.Instant

/**
 * A meal one user ate, as [com.tiop.core.engine.meal.MealLog] describes it.
 *
 * @property id Stable identifier.
 * @property userId Identifier of the user.
 * @property dishId The dish eaten.
 * @property eatenAt When it was eaten.
 * @property portions How many usual portions the user ate.
 * @property origin Where it came from.
 * @property cookedBy Who cooked it; `null` when the user did, or when it was bought.
 * @property placeId The place it was bought at; `null` when unknown or not bought.
 * @property priceFcfa What it cost, in CFA francs; `null` when unknown or not bought.
 * @property photoUri The photo of the meal; `null` for none.
 * @property healthRecordId The client record ID of the meal in Health Connect.
 * @property healthSentAt When it was last sent to Health Connect; `null` until it is.
 */
@Entity(
    tableName = "meal_logs",
    foreignKeys = [
        ForeignKey(
            entity = DishEntity::class,
            parentColumns = ["id"],
            childColumns = ["dishId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("dishId"), Index("userId", "eatenAt")],
)
internal data class MealLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val dishId: String,
    val eatenAt: Instant,
    val portions: Double,
    val origin: MealOrigin,
    val cookedBy: String?,
    val placeId: String?,
    val priceFcfa: Int?,
    val photoUri: String?,
    val healthRecordId: String,
    val healthSentAt: Instant?,
)
