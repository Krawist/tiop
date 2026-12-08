package com.tiop.feature.today

import com.tiop.core.design.component.WeekDayState
import com.tiop.core.engine.week.WeekState
import java.time.LocalDate

/**
 * What « Aujourd'hui » shows.
 *
 * @property loading Whether the day is still being read.
 * @property date Today.
 * @property firstName The user's first name; `null` when they gave none.
 * @property week The state of the week; `null` while it loads.
 * @property days How each day of the week shows, Monday first.
 * @property leftovers The leftovers still good.
 * @property eatenToday The dish of the last main meal logged today; `null` before the first.
 * @property suggestion The dish of the day; `null` when no dish fits.
 * @property alternatives Up to three others.
 * @property choosing Whether the sheet « Autre chose » is open.
 * @property ask What the user tells Tiop they have, as typed.
 * @property question The oldest expense of Cauri to ask « C'était quoi ? » about; `null` for none.
 * @property cauriConnected Whether « J'y vais » sends the expense to Cauri.
 */
internal data class TodayUiState(
    val loading: Boolean,
    val date: LocalDate,
    val firstName: String?,
    val week: WeekState?,
    val days: List<WeekDayState>,
    val leftovers: List<LeftoverLine>,
    val eatenToday: String?,
    val suggestion: SuggestedDish?,
    val alternatives: List<SuggestedDish>,
    val choosing: Boolean,
    val ask: String,
    val question: ExpenseQuestion?,
    val cauriConnected: Boolean,
)
