package com.tiop.feature.today.reminder

/** Where a reminder notification opens the app. */
sealed interface ReminderTarget {
    /** « Question du matin ». */
    data object Morning : ReminderTarget

    /** « Aujourd'hui », with the dish of the day and « Autre chose ». */
    data object Today : ReminderTarget

    /**
     * The page of a dish to cook.
     *
     * @property dishId The dish.
     */
    data class Recipe(val dishId: String) : ReminderTarget

    /** « Enregistrer un repas », to eat a leftover. */
    data object LogMeal : ReminderTarget
}
