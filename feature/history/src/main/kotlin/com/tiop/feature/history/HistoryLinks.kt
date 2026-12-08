package com.tiop.feature.history

import java.time.LocalDate

/**
 * What « Historique » opens.
 *
 * @property onAddMeal Opens « Enregistrer un repas ».
 * @property onOpenNutrition Opens the nutrition of a dish at the portions of a meal eaten.
 * @property onOpenDay Opens the summary of a day.
 */
internal data class HistoryLinks(
    val onAddMeal: () -> Unit,
    val onOpenNutrition: (dishId: String, portions: Double) -> Unit,
    val onOpenDay: (LocalDate) -> Unit,
)
