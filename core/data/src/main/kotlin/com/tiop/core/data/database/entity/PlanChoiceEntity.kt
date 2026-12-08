package com.tiop.core.data.database.entity

import androidx.room.Entity
import com.tiop.core.engine.plan.PlanKind
import java.time.LocalDate

/**
 * What one user chose for one day of the plan.
 *
 * @property userId Identifier of the user.
 * @property date The day.
 * @property kind What they will do.
 * @property dishId The dish to cook or to buy; `null` when someone else cooks.
 */
@Entity(tableName = "plan_choices", primaryKeys = ["userId", "date"])
internal data class PlanChoiceEntity(val userId: String, val date: LocalDate, val kind: PlanKind, val dishId: String?)
