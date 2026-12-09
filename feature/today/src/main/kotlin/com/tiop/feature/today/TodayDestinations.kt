package com.tiop.feature.today

import java.time.LocalDate

/**
 * The pages of other features that « Aujourd'hui » opens, given by the app.
 *
 * @property onOpenSettings Opens Réglages.
 * @property onCook Opens the page of a dish to cook.
 * @property onLogMeal Opens « Enregistrer un repas ».
 * @property onOpenDay Opens « Ton bilan du jour » of a day.
 * @property onAnswerExpense Opens « Enregistrer un repas » for an expense of Cauri, with its price in francs CFA and
 *   its place, `null` when unknown.
 */
data class TodayDestinations(
    val onOpenSettings: () -> Unit,
    val onCook: (String) -> Unit,
    val onLogMeal: () -> Unit,
    val onOpenDay: (LocalDate) -> Unit,
    val onAnswerExpense: (expenseId: String, priceFcfa: Int, placeId: String?) -> Unit,
)
