package com.tiop.core.data.activity

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.DayActivityDao
import com.tiop.core.data.database.entity.DayActivityEntity
import com.tiop.core.engine.activity.DayActivity
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SEPARATOR = ","

/** Default implementation for [ActivityRepository], on Room. */
@Singleton
internal class ActivityRepositoryImpl @Inject constructor(private val dao: DayActivityDao) : ActivityRepository {
    override fun activitiesBetween(from: LocalDate, to: LocalDate): Flow<List<DayActivity>> =
        dao.observeBetween(userId = LOCAL_USER_ID, from = from, to = to).map { days -> days.map { it.toActivity() } }

    override suspend fun save(days: Collection<DayActivity>) {
        dao.save(
            days.map { day ->
                DayActivityEntity(
                    userId = LOCAL_USER_ID,
                    date = day.date,
                    activeCalories = day.activeCalories,
                    sessionEnds = day.sessionEnds?.joinToString(SEPARATOR) { it.toEpochMilli().toString() },
                    steps = day.steps,
                )
            },
        )
    }
}

/** Reads this stored day and creates its [DayActivity]. */
private fun DayActivityEntity.toActivity() = DayActivity(
    date = date,
    activeCalories = activeCalories,
    sessionEnds = sessionEnds?.split(SEPARATOR)?.filter { it.isNotEmpty() }?.map { Instant.ofEpochMilli(it.toLong()) },
    steps = steps,
)
