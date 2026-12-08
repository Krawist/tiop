package com.tiop.core.data.meal

import com.tiop.core.engine.meal.MealLog
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [MealRepository] in memory, for the tests of other modules. */
class FakeMealRepository : MealRepository {
    /** The saved meals, by identifier. */
    val meals = MutableStateFlow<Map<String, MealLog>>(emptyMap())

    override fun mealsBetween(from: Instant, to: Instant): Flow<List<MealLog>> = meals.map { saved ->
        saved.values.filter { !it.eatenAt.isBefore(from) && it.eatenAt.isBefore(to) }.sortedBy { it.eatenAt }
    }

    override suspend fun getMeal(id: String): MealLog? = meals.value[id]

    override fun mealsAt(placeId: String): Flow<List<MealLog>> =
        meals.map { saved -> saved.values.filter { it.placeId == placeId }.sortedBy { it.eatenAt } }

    override suspend fun save(meal: MealLog) {
        meals.value += meal.id to meal
    }

    override suspend fun delete(id: String) {
        meals.value -= id
    }
}
