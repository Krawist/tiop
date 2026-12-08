package com.tiop.core.data.meal

import com.tiop.core.engine.suggest.Suggestions
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [Suggester] that gives the [suggested] suggestions and remembers the minutes asked, for other modules' tests. */
class FakeSuggester : Suggester {
    /** What [suggestions] gives, whatever the day and the minutes. */
    val suggested = MutableStateFlow<Suggestions?>(null)

    /** The minutes asked last; `null` before any. */
    var askedMinutes: Int? = null

    override fun suggestions(date: LocalDate, minutes: Int?): Flow<Suggestions?> = suggested.map {
        askedMinutes = minutes
        it
    }
}
