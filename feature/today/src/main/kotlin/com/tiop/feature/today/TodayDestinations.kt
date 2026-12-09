package com.tiop.feature.today

import com.tiop.core.engine.model.Nutrient
import java.time.LocalDate

/**
 * The pages of other features that « Aujourd'hui » opens, given by the app.
 *
 * @property onOpenSettings Opens Réglages.
 * @property onCook Opens the page of a dish.
 * @property onLogMeal Opens « Enregistrer un repas ».
 * @property onOpenDay Opens « Ton bilan du jour » of a day.
 * @property onAnswerExpense Opens « Enregistrer un repas » for an expense of Cauri, with its price in francs CFA and
 *   its place, `null` when unknown.
 * @property onOpenNutrient Opens « Ton bilan du jour » of a day with the sheet of a nutrient open.
 * @property onOpenRecipes Opens the tab « Recettes ».
 * @property onOpenMap Opens the tab « Carte ».
 * @property onOpenWeek Opens the tab « Historique », on the week.
 */
data class TodayDestinations(
    val onOpenSettings: () -> Unit,
    val onCook: (String) -> Unit,
    val onLogMeal: () -> Unit,
    val onOpenDay: (LocalDate) -> Unit,
    val onAnswerExpense: (expenseId: String, priceFcfa: Int, placeId: String?) -> Unit,
    val onOpenNutrient: (LocalDate, Nutrient) -> Unit,
    val onOpenRecipes: () -> Unit,
    val onOpenMap: () -> Unit,
    val onOpenWeek: () -> Unit,
)
