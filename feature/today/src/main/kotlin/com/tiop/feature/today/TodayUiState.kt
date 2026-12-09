package com.tiop.feature.today

import com.tiop.core.engine.nutrition.NutrientHighlight
import com.tiop.core.engine.week.DayBalance
import com.tiop.core.engine.week.WeekState
import java.time.LocalDate

/**
 * What « Aujourd'hui » shows.
 *
 * @property loading Whether the day is still being read.
 * @property date Today.
 * @property firstName The user's first name; `null` when they gave none.
 * @property week The state of the week; `null` while it loads.
 * @property days How balanced each day of the week was, Monday first.
 * @property mealsThisWeek The meals logged this week, Monday to today, snacks included.
 * @property mealsToday The main meals logged today.
 * @property leftovers The leftovers still good, the first to spoil first.
 * @property eatenToday The dish of the last main meal logged today; `null` before the first.
 * @property suggestion The dish of the day; `null` when no dish fits.
 * @property highlights The nutrients that stand out in one portion of the [suggestion]; empty when unknown.
 * @property alternatives Up to three others.
 * @property choosing Whether the sheet « Autre chose » is open.
 * @property ask What the user tells Tiop they have, as typed.
 * @property question The oldest expense of Cauri to ask « C'était quoi ? » about; `null` for none.
 * @property cauriConnected Whether « J'y vais » sends the expense to Cauri.
 * @property panels The quick dishes, the places nearby, the tip and what today's meals brought.
 */
internal data class TodayUiState(
    val loading: Boolean,
    val date: LocalDate,
    val firstName: String?,
    val week: WeekState?,
    val days: List<DayBalance>,
    val mealsThisWeek: Int,
    val mealsToday: Int,
    val leftovers: List<LeftoverLine>,
    val eatenToday: String?,
    val suggestion: SuggestedDish?,
    val highlights: List<NutrientHighlight>,
    val alternatives: List<SuggestedDish>,
    val choosing: Boolean,
    val ask: String,
    val question: ExpenseQuestion?,
    val cauriConnected: Boolean,
    val panels: TodayPanels,
)
