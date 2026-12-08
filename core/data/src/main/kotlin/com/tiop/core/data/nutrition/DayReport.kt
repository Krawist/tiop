package com.tiop.core.data.nutrition

import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.nutrition.PortionNutrition
import java.time.Instant

/**
 * The nutrition of a day: its meals added up against its needs.
 *
 * @property meals The meals of the day, in the order they were eaten.
 * @property goal The goal the figures are compared against.
 * @property sportDay Whether the day is a sport day.
 * @property nutrition What the meals brought.
 * @property sentAt When the last meal of the day was sent to Samsung Health; `null` when none was.
 */
data class DayReport(
    val meals: List<DayMeal>,
    val goal: NutritionGoal,
    val sportDay: Boolean,
    val nutrition: PortionNutrition,
    val sentAt: Instant?,
)
