package com.tiop.feature.nutrition.day

import com.tiop.core.data.nutrition.DayReport
import com.tiop.core.engine.nutrition.NutritionAdvice
import java.time.LocalDate

/**
 * What « Ton bilan du jour » shows.
 *
 * @property date The day.
 * @property report Its meals added up against its needs.
 * @property advice What Tiop says of the day.
 */
internal data class DaySummaryUiState(val date: LocalDate, val report: DayReport, val advice: NutritionAdvice)
