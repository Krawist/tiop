package com.tiop.core.data.meal

import com.tiop.core.engine.suggest.Suggestions
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [Suggester] that gives the [suggested] suggestions and remembers what it was asked, for other modules' tests. */
class FakeSuggester : Suggester {
    /** What [suggestions] gives, whatever the day and the minutes. */
    val suggested = MutableStateFlow<Suggestions?>(null)

    /** The minutes asked last; `null` before any. */
    var askedMinutes: Int? = null

    /** The foods said last. */
    var askedAvailable: List<String> = emptyList()

    override fun suggestions(date: LocalDate, minutes: Int?, available: List<String>): Flow<Suggestions?> =
        suggested.map {
            askedMinutes = minutes
            askedAvailable = available
            it
        }
}
