package com.tiop.core.engine.activity

import com.tiop.core.engine.model.SportTiming
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class ActivityRulesImplTest {
    private val rules = ActivityRulesImpl()

    @Nested
    inner class ActivityThatCounts {
        @ParameterizedTest
        @EnumSource(SportTiming::class)
        fun `should count a past day as it was, whenever the user eats`(timing: SportTiming) {
            // given
            val read = DayActivity(
                date = LocalDate.parse("2026-12-07"),
                activeCalories = 500.0,
                sessionEnds = emptyList(),
                steps = null,
            )

            // when
            val counted = rules.activityThatCounts(
                read = read,
                date = LocalDate.parse("2026-12-07"),
                today = LocalDate.parse("2026-12-08"),
                now = Instant.parse("2026-12-08T10:00:00Z"),
                timing = timing,
            )

            // then
            counted.shouldNotBeNull()
        }

        @Test
        fun `should count today's sport once it has ended, for a user who eats after`() {
            // given
            val read = DayActivity(
                date = LocalDate.parse("2026-12-08"),
                activeCalories = 500.0,
                sessionEnds = listOf(Instant.parse("2026-12-08T13:00:00Z")),
                steps = null,
            )

            // when
            val counted = rules.activityThatCounts(
                read = read,
                date = LocalDate.parse("2026-12-08"),
                today = LocalDate.parse("2026-12-08"),
                now = Instant.parse("2026-12-08T14:00:00Z"),
                timing = SportTiming.AfterSport,
            )

            // then
            counted.shouldNotBeNull()
        }

        @Test
        fun `should keep the usual days before today's sport, for a user who eats after`() {
            // given
            val read = DayActivity(
                date = LocalDate.parse("2026-12-08"),
                activeCalories = 120.0,
                sessionEnds = emptyList(),
                steps = null,
            )

            // when
            val counted = rules.activityThatCounts(
                read = read,
                date = LocalDate.parse("2026-12-08"),
                today = LocalDate.parse("2026-12-08"),
                now = Instant.parse("2026-12-08T11:00:00Z"),
                timing = SportTiming.AfterSport,
            )

            // then
            counted.shouldBeNull()
        }

        @Test
        fun `should keep the usual days today, for a user who eats before the sport`() {
            // given
            val read = DayActivity(
                date = LocalDate.parse("2026-12-08"),
                activeCalories = 500.0,
                sessionEnds = listOf(Instant.parse("2026-12-08T13:00:00Z")),
                steps = null,
            )

            // when
            val counted = rules.activityThatCounts(
                read = read,
                date = LocalDate.parse("2026-12-08"),
                today = LocalDate.parse("2026-12-08"),
                now = Instant.parse("2026-12-08T14:00:00Z"),
                timing = SportTiming.BeforeSport,
            )

            // then
            counted.shouldBeNull()
        }
    }

    @Nested
    inner class SeenSportDays {
        @Test
        fun `should offer the days with a session in two weeks of four`() {
            // given
            // 2026-11-16, 11-23 and 12-07 are Mondays; 2026-11-18 is a Wednesday.
            val activities = listOf(
                session(date = "2026-11-16"),
                session(date = "2026-11-23"),
                session(date = "2026-12-07"),
                session(date = "2026-11-18"),
            )

            // when
            val seen = rules.seenSportDays(activities = activities, usual = setOf(DayOfWeek.SATURDAY))

            // then
            seen.shouldNotBeNull() shouldContainExactlyInAnyOrder setOf(DayOfWeek.MONDAY)
        }

        @Test
        fun `should offer nothing when the sessions agree with the usual days`() {
            // given
            val activities = listOf(session(date = "2026-11-16"), session(date = "2026-11-23"))

            // when
            val seen = rules.seenSportDays(activities = activities, usual = setOf(DayOfWeek.MONDAY))

            // then
            seen.shouldBeNull()
        }

        @Test
        fun `should offer nothing when no session was seen in four weeks`() {
            // given
            val activities = listOf(
                DayActivity(
                    date = LocalDate.parse("2026-11-16"),
                    activeCalories = 0.0,
                    sessionEnds = emptyList(),
                    steps = 0,
                ),
                DayActivity(
                    date = LocalDate.parse("2026-11-23"),
                    activeCalories = 0.0,
                    sessionEnds = emptyList(),
                    steps = 0,
                ),
            )

            // when
            val seen = rules.seenSportDays(activities = activities, usual = setOf(DayOfWeek.MONDAY))

            // then
            seen.shouldBeNull()
        }

        @Test
        fun `should offer nothing when no session was read`() {
            // given
            val activities = listOf(
                DayActivity(
                    date = LocalDate.parse("2026-11-16"),
                    activeCalories = 300.0,
                    sessionEnds = null,
                    steps = 9_000,
                ),
            )

            // when
            val seen = rules.seenSportDays(activities = activities, usual = setOf(DayOfWeek.MONDAY))

            // then
            seen.shouldBeNull()
        }
    }

    /** Returns a day of one session, ended at noon. */
    private fun session(date: String) = DayActivity(
        date = LocalDate.parse(date),
        activeCalories = null,
        sessionEnds = listOf(Instant.parse("${date}T12:00:00Z")),
        steps = null,
    )
}
