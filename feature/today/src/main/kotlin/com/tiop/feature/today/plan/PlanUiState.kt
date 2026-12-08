package com.tiop.feature.today.plan

import com.tiop.core.engine.share.Menu
import com.tiop.core.engine.suggest.Suggestion
import java.time.LocalDate

/**
 * What « Plan de la semaine » shows.
 *
 * @property days The days of the week, Monday to Sunday, from today for the days not logged.
 * @property saturdayCoversSunday Whether Saturday is cooked for two days, covering Sunday.
 * @property choosing The day whose sheet is open; `null` when none is.
 * @property others The other dishes Tiop offers for that day, with their names.
 * @property nextMenu The menu of the next day to cook, to send to the person who cooks it; `null` for none.
 * @property nextMenuDate The day of [nextMenu].
 */
internal data class PlanUiState(
    val days: List<PlanDayRow>,
    val saturdayCoversSunday: Boolean,
    val choosing: LocalDate?,
    val others: List<Pair<Suggestion, String>>,
    val nextMenu: Menu?,
    val nextMenuDate: LocalDate?,
)
