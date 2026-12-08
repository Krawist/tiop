package com.tiop.core.engine.suggest

import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.model.Cuisine
import com.tiop.core.engine.model.Exclusion
import com.tiop.core.engine.week.RhythmStat
import com.tiop.core.engine.week.WeekState
import java.time.LocalDate

/**
 * What the suggestion is made from.
 *
 * @property date The day suggested for.
 * @property candidates The dishes of the catalogue.
 * @property leftovers The leftovers still good.
 * @property exclusions The foods the user never wants.
 * @property week The state of the week.
 * @property rhythm How the user usually eats on this day of the week; `null` before enough history.
 * @property minutes The time the user has to cook, in minutes; `null` when not said.
 * @property cuisine The user's base cuisine; `null` when not chosen.
 * @property available Foods the user says they have, such as « thon » or « plantain », which raise the dishes that
 *   use them; empty when they said nothing.
 * @property buyOptions The dishes the user can buy now at places they know, the best for each dish first; their dishes
 *   are among the [candidates].
 */
data class SuggestionInput(
    val date: LocalDate,
    val candidates: List<SuggestionCandidate>,
    val leftovers: List<Leftover>,
    val exclusions: List<Exclusion>,
    val week: WeekState,
    val rhythm: RhythmStat?,
    val minutes: Int?,
    val cuisine: Cuisine?,
    val available: List<String> = emptyList(),
    val buyOptions: List<BuyOption> = emptyList(),
)
