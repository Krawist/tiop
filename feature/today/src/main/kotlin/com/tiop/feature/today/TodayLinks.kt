package com.tiop.feature.today

/**
 * What « Aujourd'hui » opens: Réglages, the page of a recipe to cook, and « Enregistrer un repas ».
 *
 * @property onOpenSettings Opens Réglages.
 * @property onCook Opens the page of the dish to cook.
 * @property onLogMeal Opens « Enregistrer un repas ».
 */
internal data class TodayLinks(val onOpenSettings: () -> Unit, val onCook: (String) -> Unit, val onLogMeal: () -> Unit)
