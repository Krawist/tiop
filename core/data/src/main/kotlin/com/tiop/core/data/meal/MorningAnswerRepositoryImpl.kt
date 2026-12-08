package com.tiop.core.data.meal

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.MorningAnswerDao
import com.tiop.core.data.database.entity.MorningAnswerEntity
import com.tiop.core.engine.meal.MorningAnswer
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [MorningAnswerRepository], on Room. */
@Singleton
internal class MorningAnswerRepositoryImpl @Inject constructor(private val dao: MorningAnswerDao) :
    MorningAnswerRepository {
    override fun answersBetween(from: LocalDate, to: LocalDate): Flow<Map<LocalDate, MorningAnswer>> =
        dao.observeBetween(userId = LOCAL_USER_ID, from = from, to = to)
            .map { answers -> answers.associate { it.date to it.answer } }

    override suspend fun save(date: LocalDate, answer: MorningAnswer) {
        dao.save(MorningAnswerEntity(userId = LOCAL_USER_ID, date = date, answer = answer))
    }
}
