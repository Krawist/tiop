package com.tiop.feature.today

import java.time.LocalDate

/**
 * What « Aujourd'hui » opens: Réglages, the page of a recipe to cook, « Enregistrer un repas » and the summary of the
 * day.
 *
 * @property onOpenSettings Opens Réglages.
 * @property onCook Opens the page of the dish to cook.
 * @property onLogMeal Opens « Enregistrer un repas ».
 * @property onOpenDay Opens « Ton bilan du jour » of a day.
 */
internal data class TodayLinks(
    val onOpenSettings: () -> Unit,
    val onCook: (String) -> Unit,
    val onLogMeal: () -> Unit,
    val onOpenDay: (LocalDate) -> Unit,
)
