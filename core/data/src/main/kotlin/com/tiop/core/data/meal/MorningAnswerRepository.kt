package com.tiop.core.data.meal

import com.tiop.core.engine.meal.MorningAnswer
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** The user's answers to « Il y a quelque chose à manger aujourd'hui ? », one per day. */
interface MorningAnswerRepository {
    /** The answers from [from] to [to] included, by day, again after each change. */
    fun answersBetween(from: LocalDate, to: LocalDate): Flow<Map<LocalDate, MorningAnswer>>

    /** Saves the [answer] of the [date], replacing the one given before. */
    suspend fun save(date: LocalDate, answer: MorningAnswer)
}
