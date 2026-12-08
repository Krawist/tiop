package com.tiop.core.engine.plan

import com.tiop.core.engine.suggest.SuggestionInput
import com.tiop.core.engine.week.RhythmStat
import java.time.LocalDate

/**
 * What the plan of the week is made from.
 *
 * @property suggestion What a suggestion of today is made from: the dishes, the leftovers, the exclusions, the week.
 * @property days The days to plan, in order, such as Monday to Sunday.
 * @property rhythm How the user usually eats on each day of the week; empty before enough history.
 * @property eaten The dish of the main meal logged on each day, by day.
 * @property choices What the user chose for some days, by day.
 */
data class PlanInput(
    val suggestion: SuggestionInput,
    val days: List<LocalDate>,
    val rhythm: List<RhythmStat>,
    val eaten: Map<LocalDate, String>,
    val choices: Map<LocalDate, PlanChoice>,
)
