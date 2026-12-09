package com.tiop.feature.today

import com.tiop.core.engine.model.Nutrient
import java.time.LocalDate

/**
 * What « Aujourd'hui » opens: Réglages, the page of a recipe, « Enregistrer un repas », the summary of the day, the
 * plan of the week and the other tabs.
 *
 * @property onOpenSettings Opens Réglages.
 * @property onCook Opens the page of a dish.
 * @property onLogMeal Opens « Enregistrer un repas ».
 * @property onOpenDay Opens « Ton bilan du jour » of a day.
 * @property onAnswer Opens « Enregistrer un repas » for an expense of Cauri: « C'était quoi ? ».
 * @property onOpenPlan Opens « Plan de la semaine ».
 * @property onOpenNutrient Opens the sheet of a nutrient over the summary of a day.
 * @property onOpenRecipes Opens the tab « Recettes ».
 * @property onOpenMap Opens the tab « Carte ».
 * @property onOpenWeek Opens the week in « Historique ».
 */
internal data class TodayLinks(
    val onOpenSettings: () -> Unit,
    val onCook: (String) -> Unit,
    val onLogMeal: () -> Unit,
    val onOpenDay: (LocalDate) -> Unit,
    val onAnswer: (ExpenseQuestion) -> Unit,
    val onOpenPlan: () -> Unit,
    val onOpenNutrient: (LocalDate, Nutrient) -> Unit,
    val onOpenRecipes: () -> Unit,
    val onOpenMap: () -> Unit,
    val onOpenWeek: () -> Unit,
)
