package com.tiop.core.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.aggregate.AggregateMetric
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.tiop.core.engine.activity.DayActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import javax.inject.Inject
import javax.inject.Singleton

/** Default implementation for [HealthReader], on the Health Connect client. */
@Singleton
internal class HealthReaderImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: Clock,
) : HealthReader {
    private val client by lazy { HealthConnectClient.getOrCreate(context) }

    override suspend fun activities(from: LocalDate, to: LocalDate): List<DayActivity> {
        val granted = client.permissionController.getGrantedPermissions()
        val calories = HealthPermissions.readActiveCalories.takeIf { it in granted }?.let {
            totalsByDay(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL, from, to).mapValues {
                it.value.inKilocalories
            }
        }
        val steps = HealthPermissions.readSteps.takeIf { it in granted }?.let {
            totalsByDay(StepsRecord.COUNT_TOTAL, from, to)
        }
        val sessions = HealthPermissions.readSessions.takeIf { it in granted }?.let { sessionEndsByDay(from, to) }
        return generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.map { day ->
            val dayCalories = calories?.get(day)
            val daySteps = steps?.get(day)
            DayActivity(
                date = day,
                activeCalories = dayCalories,
                // A day Samsung Health shared nothing of says nothing: it is not a day without sport. A day it shared
                // calories or steps of, without a session, is one.
                sessionEnds = sessions?.let { byDay ->
                    byDay[day] ?: emptyList<Instant>().takeIf { dayCalories != null || daySteps != null }
                },
                steps = daySteps,
            )
        }.toList()
    }

    override suspend fun latestWeight(from: LocalDate): MeasuredWeight? =
        if (HealthPermissions.readWeight in client.permissionController.getGrantedPermissions()) {
            client.readRecords(
                ReadRecordsRequest(
                    recordType = WeightRecord::class,
                    timeRangeFilter = TimeRangeFilter.after(startOf(from)),
                    ascendingOrder = false,
                    pageSize = 1,
                ),
            ).records.firstOrNull()?.let { MeasuredWeight(kilograms = it.weight.inKilograms, measuredAt = it.time) }
        } else {
            null
        }

    /** Returns the total of the [metric] on each day from [from] to [to], by day; a day without any is left out. */
    private suspend fun <T : Any> totalsByDay(
        metric: AggregateMetric<T>,
        from: LocalDate,
        to: LocalDate,
    ): Map<LocalDate, T> = client.aggregateGroupByPeriod(
        AggregateGroupByPeriodRequest(
            metrics = setOf(metric),
            timeRangeFilter = TimeRangeFilter.between(from.atStartOfDay(), to.plusDays(1).atStartOfDay()),
            timeRangeSlicer = Period.ofDays(1),
        ),
    ).mapNotNull { day -> day.result[metric]?.let { day.startTime.toLocalDate() to it } }.toMap()

    /** Returns when each exercise session from [from] to [to] ended, by the day it started. */
    private suspend fun sessionEndsByDay(from: LocalDate, to: LocalDate): Map<LocalDate, List<Instant>> =
        client.readRecords(
            ReadRecordsRequest(
                recordType = ExerciseSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startOf(from), startOf(to.plusDays(1))),
            ),
        ).records.groupBy(
            keySelector = { it.startTime.atZone(clock.zone).toLocalDate() },
            valueTransform = { it.endTime },
        )

    /** Returns when the [day] starts, in the phone's time zone. */
    private fun startOf(day: LocalDate): Instant = day.atStartOfDay(clock.zone).toInstant()
}
