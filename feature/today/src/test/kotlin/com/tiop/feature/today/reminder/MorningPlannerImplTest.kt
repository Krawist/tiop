package com.tiop.feature.today.reminder

import com.tiop.core.data.meal.FakeLeftoverRepository
import com.tiop.core.data.meal.FakeMealRepository
import com.tiop.core.data.meal.FakeMorningAnswerRepository
import com.tiop.core.data.meal.FakeWeekReview
import com.tiop.core.engine.meal.Leftover
import com.tiop.core.engine.meal.MorningAnswer
import com.tiop.core.engine.meal.ReminderRulesImpl
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class MorningPlannerImplTest {
    private val answers = FakeMorningAnswerRepository()
    private val leftovers = FakeLeftoverRepository()
    private val planner = MorningPlannerImpl(
        meals = FakeMealRepository(),
        answers = answers,
        leftovers = leftovers,
        review = FakeWeekReview(),
        rules = ReminderRulesImpl(),
        clock = Clock.fixed(Instant.parse("2026-12-08T07:45:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class ShouldAsk {
        @Test
        fun `should ask when nothing is known for the day`() = runTest {
            // when
            val ask = planner.shouldAsk(LocalDate.parse("2026-12-08"))

            // then
            ask.shouldBeTrue()
        }

        @Test
        fun `should not ask once answered`() = runTest {
            // given
            answers.save(date = LocalDate.parse("2026-12-08"), answer = MorningAnswer.Nothing)

            // when
            val ask = planner.shouldAsk(LocalDate.parse("2026-12-08"))

            // then
            ask.shouldBeFalse()
        }

        @Test
        fun `should not ask when a whole portion of a leftover is still good`() = runTest {
            // given
            leftovers.save(Leftover(dishId = "my-dish-id", portions = 1.0, goodUntil = LocalDate.parse("2026-12-08")))

            // when
            val ask = planner.shouldAsk(LocalDate.parse("2026-12-08"))

            // then
            ask.shouldBeFalse()
        }

        @Test
        fun `should ask when the leftover spoiled yesterday`() = runTest {
            // given
            leftovers.save(Leftover(dishId = "my-dish-id", portions = 2.0, goodUntil = LocalDate.parse("2026-12-07")))

            // when
            val ask = planner.shouldAsk(LocalDate.parse("2026-12-08"))

            // then
            ask.shouldBeTrue()
        }
    }
}
