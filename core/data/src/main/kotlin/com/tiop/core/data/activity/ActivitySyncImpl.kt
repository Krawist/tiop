package com.tiop.core.data.activity

import com.tiop.core.data.health.HealthReader
import com.tiop.core.data.health.MeasuredWeight
import com.tiop.core.data.nutrition.NutritionProfileRepository
import com.tiop.core.engine.model.NutritionProfile
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

// Tiop reads the last 30 days only: Health Connect asks a permission of its own for anything older.
private const val READ_DAYS = 29L
private const val TENTHS = 10.0

/** Default implementation for [ActivitySync]. */
@Singleton
internal class ActivitySyncImpl @Inject constructor(
    private val reader: HealthReader,
    private val activities: ActivityRepository,
    private val profiles: NutritionProfileRepository,
    private val clock: Clock,
) : ActivitySync {
    override suspend fun sync() {
        val profile = profiles.profile.first()
        if (profile.sendToHealthConnect) {
            val today = LocalDate.now(clock)
            val from = today.minusDays(READ_DAYS)
            activities.save(reader.activities(from = from, to = today))
            withWeight(profile = profile, measured = reader.latestWeight(from), now = clock.instant())
                ?.let { profiles.saveProfile(it) }
        }
    }

    /**
     * Returns the [profile] with the [measured] weight when it is newer than the profile's; `null` when nothing
     * changes. A weight typed before Tiop knew when ([NutritionProfile.weightUpdatedAt] `null`) is dated [now], so
     * that only a later measure replaces it.
     */
    private fun withWeight(profile: NutritionProfile, measured: MeasuredWeight?, now: Instant): NutritionProfile? {
        val updatedAt = profile.weightUpdatedAt
        return when {
            measured != null && (profile.weightKg == null || updatedAt != null && measured.measuredAt > updatedAt) ->
                profile.copy(
                    weightKg = (measured.kilograms * TENTHS).roundToInt() / TENTHS,
                    weightUpdatedAt = measured.measuredAt,
                    weightFromHealth = true,
                )
            updatedAt == null && profile.weightKg != null -> profile.copy(weightUpdatedAt = now)
            else -> null
        }
    }
}
