package com.tiop.core.data.meal

import com.tiop.core.engine.meal.MorningAnswer
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [MorningAnswerRepository] in memory, for the tests of other modules. */
class FakeMorningAnswerRepository : MorningAnswerRepository {
    /** The saved answers, by day. */
    val saved = MutableStateFlow<Map<LocalDate, MorningAnswer>>(emptyMap())

    override fun answersBetween(from: LocalDate, to: LocalDate): Flow<Map<LocalDate, MorningAnswer>> =
        saved.map { answers -> answers.filterKeys { it in from..to } }

    override suspend fun save(date: LocalDate, answer: MorningAnswer) {
        saved.value += date to answer
    }
}
