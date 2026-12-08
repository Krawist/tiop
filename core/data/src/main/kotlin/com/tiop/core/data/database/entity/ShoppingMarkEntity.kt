package com.tiop.core.data.database.entity

import androidx.room.Entity
import com.tiop.core.engine.shopping.Shop
import java.time.LocalDate

/**
 * What the user did with an item of the shopping list of one week: ticked, priced, or added by hand.
 *
 * @property userId Identifier of the user.
 * @property weekStart The Monday of the week of the list.
 * @property key The item: the ID of its food, or « custom- » and an ID for an item added by hand.
 * @property name Its name, for an item added by hand; empty otherwise.
 * @property quantity How much, as the user wrote it, for an item added by hand; `null` otherwise.
 * @property shop Where it is bought.
 * @property ticked Whether it is bought.
 * @property priceFcfa What it costs, in CFA francs; `null` when the user gave no price.
 * @property custom Whether the user added it by hand.
 */
@Entity(tableName = "shopping_marks", primaryKeys = ["userId", "weekStart", "key"])
internal data class ShoppingMarkEntity(
    val userId: String,
    val weekStart: LocalDate,
    val key: String,
    val name: String,
    val quantity: String?,
    val shop: Shop,
    val ticked: Boolean,
    val priceFcfa: Int?,
    val custom: Boolean,
)
