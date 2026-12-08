package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tiop.core.engine.expense.FoodExpenseKind
import com.tiop.core.engine.expense.FoodExpenseState
import java.time.Instant

/**
 * A food expense of Cauri, kept to ask what was eaten.
 *
 * @property id Cauri's identifier of the expense.
 * @property userId Identifier of the user.
 * @property amountFcfa What was paid, in CFA francs.
 * @property spentAt When it was paid.
 * @property merchant The name of the place; `null` when unknown.
 * @property kind Where it was paid.
 * @property state Where Tiop stands with it.
 * @property mealId The meal it is linked to; `null` while none is.
 */
@Entity(tableName = "food_expenses")
internal data class FoodExpenseEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val amountFcfa: Int,
    val spentAt: Instant,
    val merchant: String?,
    val kind: FoodExpenseKind,
    val state: FoodExpenseState,
    val mealId: String?,
)
