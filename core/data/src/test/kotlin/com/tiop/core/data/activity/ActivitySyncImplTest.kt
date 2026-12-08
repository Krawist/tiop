package com.tiop.core.data.activity

import com.tiop.core.data.health.FakeHealthReader
import com.tiop.core.data.health.MeasuredWeight
import com.tiop.core.data.nutrition.FakeNutritionProfileRepository
import com.tiop.core.engine.activity.DayActivity
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class ActivitySyncImplTest {
    private val reader = FakeHealthReader()
    private val activities = FakeActivityRepository()
    private val profiles = FakeNutritionProfileRepository()
    private val sync = ActivitySyncImpl(
        reader = reader,
        activities = activities,
        profiles = profiles,
        clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC),
    )

    @Nested
    inner class Sync {
        @Test
        fun `should keep the activity read when linked`() = runTest {
            // given
            profiles.saveProfile(profiles.profile.value.copy(sendToHealthConnect = true))
            reader.days = listOf(
                DayActivity(
                    date = LocalDate.parse("2026-12-08"),
                    activeCalories = 450.0,
                    sessionEnds = null,
                    steps = 8_000,
                ),
            )

            // when
            sync.sync()

            // then
            activities.saved.value.keys shouldContainExactly setOf(LocalDate.parse("2026-12-08"))
        }

        @Test
        fun `should read nothing when not linked`() = runTest {
            // given
            reader.days = listOf(
                DayActivity(
                    date = LocalDate.parse("2026-12-08"),
                    activeCalories = 450.0,
                    sessionEnds = null,
                    steps = 8_000,
                ),
            )

            // when
            sync.sync()

            // then
            activities.saved.value.shouldBeEmpty()
        }

        @Test
        fun `should take a weight measured after the one typed`() = runTest {
            // given
            profiles.saveProfile(
                profiles.profile.value.copy(
                    sendToHealthConnect = true,
                    weightKg = 72.5,
                    weightUpdatedAt = Instant.parse("2026-12-01T08:00:00Z"),
                ),
            )
            reader.weight = MeasuredWeight(kilograms = 71.84, measuredAt = Instant.parse("2026-12-07T07:00:00Z"))

            // when
            sync.sync()

            // then
            val profile = profiles.profile.value
            profile.weightKg.shouldNotBeNull() shouldBe 71.8
            profile.weightFromHealth.shouldBeTrue()
        }

        @Test
        fun `should keep a weight typed after the one measured`() = runTest {
            // given
            profiles.saveProfile(
                profiles.profile.value.copy(
                    sendToHealthConnect = true,
                    weightKg = 72.5,
                    weightUpdatedAt = Instant.parse("2026-12-08T08:00:00Z"),
                ),
            )
            reader.weight = MeasuredWeight(kilograms = 71.8, measuredAt = Instant.parse("2026-12-07T07:00:00Z"))

            // when
            sync.sync()

            // then
            profiles.profile.value.weightKg.shouldNotBeNull() shouldBe 72.5
            profiles.profile.value.weightFromHealth.shouldBeFalse()
        }

        @Test
        fun `should date a weight typed before Tiop kept the date, so that only a later measure replaces it`() =
            runTest {
                // given
                profiles.saveProfile(profiles.profile.value.copy(sendToHealthConnect = true, weightKg = 72.5))
                reader.weight = MeasuredWeight(kilograms = 71.8, measuredAt = Instant.parse("2026-12-07T07:00:00Z"))

                // when
                sync.sync()

                // then
                val profile = profiles.profile.value
                profile.weightKg.shouldNotBeNull() shouldBe 72.5
                profile.weightUpdatedAt.shouldNotBeNull().toString() shouldBe "2026-12-08T10:00:00Z"
            }
    }
}
