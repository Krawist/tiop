package com.tiop.feature.history

import java.time.LocalDate

/**
 * The meals of one day in « Historique ».
 *
 * @property date The day.
 * @property meals Its meals, the last eaten first.
 */
internal data class MealDay(val date: LocalDate, val meals: List<MealRow>)
