package com.tiop.core.data.meal

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.meal.MorningAnswer
import io.kotest.matchers.maps.shouldContainExactly
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MorningAnswerRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: MorningAnswerRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = MorningAnswerRepositoryImpl(database.morningAnswerDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class AnswersBetween {
        @Test
        fun `should give the answers of the days asked only`() = runTest {
            // given
            repository.save(date = LocalDate.parse("2026-12-07"), answer = MorningAnswer.Bought)
            repository.save(date = LocalDate.parse("2026-12-08"), answer = MorningAnswer.Leftovers)

            // when
            val answers = repository.answersBetween(
                from = LocalDate.parse("2026-12-08"),
                to = LocalDate.parse("2026-12-08"),
            ).first()

            // then
            answers shouldContainExactly mapOf(LocalDate.parse("2026-12-08") to MorningAnswer.Leftovers)
        }
    }

    @Nested
    inner class Save {
        @Test
        fun `should replace the answer given before on the same day`() = runTest {
            // given
            repository.save(date = LocalDate.parse("2026-12-08"), answer = MorningAnswer.Nothing)

            // when
            repository.save(date = LocalDate.parse("2026-12-08"), answer = MorningAnswer.SomeoneCooks)

            // then
            repository.answersBetween(from = LocalDate.parse("2026-12-08"), to = LocalDate.parse("2026-12-08"))
                .first() shouldContainExactly mapOf(LocalDate.parse("2026-12-08") to MorningAnswer.SomeoneCooks)
        }
    }
}
