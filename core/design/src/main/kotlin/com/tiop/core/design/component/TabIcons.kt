package com.tiop.core.design.component

/** The icons of the tabs of the [TiopBottomBar]. */
object TabIcons {
    /** Aujourd'hui: a steaming bowl, the meal of the day. */
    val Today = TabIcon(
        shape = "M3.5 11h17c0 4.7-3.8 8.5-8.5 8.5S3.5 15.7 3.5 11z",
        line = "M9 3.5c-.9 1 .9 2 0 3.5M13 3.5c-.9 1 .9 2 0 3.5M9 22h6",
    )

    /** Recettes: a chef's hat. */
    val Recipes = TabIcon(
        shape = "M7 15a4 4 0 1 1 1.3-7.8 4 4 0 0 1 7.4 0A4 4 0 1 1 17 15v4.5a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1z",
        line = "M7 16.5h10",
    )

    /** Carte: a folded map. */
    val Places = TabIcon(
        shape = "M3.5 6.2 9 4l6 2.4 5.5-2.2v13.6L15 20l-6-2.4-5.5 2.2z",
        line = "M9 4.5v12.8M15 6.8v12.6",
    )

    /** Historique: a calendar, the meals day by day. */
    val History = TabIcon(
        shape = "M5 5.5h14a1.5 1.5 0 0 1 1.5 1.5v12A1.5 1.5 0 0 1 19 20.5H5" +
            "A1.5 1.5 0 0 1 3.5 19V7A1.5 1.5 0 0 1 5 5.5z",
        line = "M8 3v4M16 3v4M3.5 10.5h17M9 15l2 2 4-4",
    )
}
