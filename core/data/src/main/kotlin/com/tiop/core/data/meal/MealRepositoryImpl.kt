package com.tiop.core.data.meal

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.MealDao
import com.tiop.core.data.database.entity.MealLogEntity
import com.tiop.core.engine.meal.MealLog
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [MealRepository], on Room. */
@Singleton
internal class MealRepositoryImpl @Inject constructor(private val dao: MealDao) : MealRepository {
    override fun mealsBetween(from: Instant, to: Instant): Flow<List<MealLog>> =
        dao.observeBetween(userId = LOCAL_USER_ID, from = from, to = to).map { meals -> meals.map { it.toMealLog() } }

    override suspend fun getMeal(id: String): MealLog? = dao.get(userId = LOCAL_USER_ID, id = id)?.toMealLog()

    override fun mealsAt(placeId: String): Flow<List<MealLog>> =
        dao.observeAt(userId = LOCAL_USER_ID, placeId = placeId).map { meals -> meals.map { it.toMealLog() } }

    override suspend fun save(meal: MealLog) {
        dao.save(meal.toEntity())
    }

    override suspend fun delete(id: String) {
        dao.delete(userId = LOCAL_USER_ID, id = id)
    }
}

/** Reads this stored meal and creates its [MealLog]. */
private fun MealLogEntity.toMealLog() = MealLog(
    id = id,
    dishId = dishId,
    eatenAt = eatenAt,
    portions = portions,
    origin = origin,
    cookedBy = cookedBy,
    placeId = placeId,
    priceFcfa = priceFcfa,
    photoUri = photoUri,
    healthRecordId = healthRecordId,
    healthSentAt = healthSentAt,
)

/** Reads this meal and creates its row for the local user. */
private fun MealLog.toEntity() = MealLogEntity(
    id = id,
    userId = LOCAL_USER_ID,
    dishId = dishId,
    eatenAt = eatenAt,
    portions = portions,
    origin = origin,
    cookedBy = cookedBy,
    placeId = placeId,
    priceFcfa = priceFcfa,
    photoUri = photoUri,
    healthRecordId = healthRecordId,
    healthSentAt = healthSentAt,
)
