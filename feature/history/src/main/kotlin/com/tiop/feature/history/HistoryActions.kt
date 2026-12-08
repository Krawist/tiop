package com.tiop.feature.history

import com.tiop.core.engine.meal.PortionSize

/** What the user does on « Historique ». */
internal interface HistoryActions {
    /** Shows the [period]. */
    fun onPeriodSelected(period: HistoryPeriod)

    /** Opens the sheet of the meal [row], or closes it when `null`. */
    fun onEdit(row: MealRow?)

    /** Changes the portion of the meal being edited to [size]. */
    fun onResize(size: PortionSize)

    /** Deletes the meal being edited. */
    fun onDelete()
}
