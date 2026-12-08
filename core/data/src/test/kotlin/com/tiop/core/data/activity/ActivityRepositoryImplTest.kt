package com.tiop.core.data.activity

import com.tiop.core.data.database.TiopDatabase
import com.tiop.core.data.database.inMemoryDatabase
import com.tiop.core.engine.activity.DayActivity
import io.kotest.matchers.collections.shouldContainExactly
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ActivityRepositoryImplTest {
    private lateinit var database: TiopDatabase
    private lateinit var repository: ActivityRepositoryImpl

    @BeforeEach
    fun setUp() {
        database = inMemoryDatabase()
        repository = ActivityRepositoryImpl(database.dayActivityDao())
    }

    @AfterEach
    fun tearDown() {
        database.close()
    }

    @Nested
    inner class Save {
        @Test
        fun `should keep the sessions, and tell none from not read`() = runTest {
            // given
            val days = listOf(
                DayActivity(
                    date = LocalDate.parse("2026-12-07"),
                    activeCalories = 450.0,
                    sessionEnds = listOf(Instant.parse("2026-12-07T17:00:00Z")),
                    steps = 9_000,
                ),
                DayActivity(
                    date = LocalDate.parse("2026-12-08"),
                    activeCalories = null,
                    sessionEnds = emptyList(),
                    steps = null,
                ),
                DayActivity(
                    date = LocalDate.parse("2026-12-09"),
                    activeCalories = null,
                    sessionEnds = null,
                    steps = null,
                ),
            )

            // when
            repository.save(days)

            // then
            repository.activitiesBetween(from = LocalDate.parse("2026-12-07"), to = LocalDate.parse("2026-12-09"))
                .first() shouldContainExactly days
        }
    }
}
