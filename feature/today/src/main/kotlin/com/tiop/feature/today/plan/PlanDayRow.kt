package com.tiop.feature.today.plan

import com.tiop.core.engine.plan.PlannedDay

/**
 * A day of the plan as « Plan de la semaine » shows it.
 *
 * @property day The day planned.
 * @property dishName The name of its dish; empty when someone else cooks.
 * @property past Whether the day is gone or eaten: it can no longer be changed.
 */
internal data class PlanDayRow(val day: PlannedDay, val dishName: String, val past: Boolean)
