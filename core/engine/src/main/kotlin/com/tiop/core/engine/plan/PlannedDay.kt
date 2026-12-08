package com.tiop.core.engine.plan

import com.tiop.core.engine.suggest.BuyOption
import java.time.LocalDate

/**
 * One day of the plan.
 *
 * @property date The day.
 * @property kind What it asks.
 * @property dishId The dish of the day; `null` when someone else cooks.
 * @property days For a dish to cook, how many days it covers: 2 when the next day eats its leftovers.
 * @property minutes For a dish to cook, its total time; `null` when unknown.
 * @property buy For a dish to buy, where and for how much; `null` otherwise.
 * @property chosen Whether the user chose it, rather than Tiop.
 */
data class PlannedDay(
    val date: LocalDate,
    val kind: PlanKind,
    val dishId: String?,
    val days: Int,
    val minutes: Int?,
    val buy: BuyOption?,
    val chosen: Boolean,
)
