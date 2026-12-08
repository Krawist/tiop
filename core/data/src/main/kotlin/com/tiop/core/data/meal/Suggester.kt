package com.tiop.core.data.meal

import com.tiop.core.engine.suggest.Suggestions
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Today's meal, chosen from the catalogue, the leftovers, the week and the rhythm. */
interface Suggester {
    /**
     * Today's [Suggestions] for [date], with [minutes] to cook when the user said it; `null` when no dish fits. Again
     * after each change of what it depends on.
     */
    fun suggestions(date: LocalDate, minutes: Int?): Flow<Suggestions?>
}
