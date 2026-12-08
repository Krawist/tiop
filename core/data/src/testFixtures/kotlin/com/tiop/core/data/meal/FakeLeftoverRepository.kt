package com.tiop.core.data.meal

import com.tiop.core.engine.meal.Leftover
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [LeftoverRepository] in memory, for the tests of other modules. */
class FakeLeftoverRepository : LeftoverRepository {
    /** The saved leftovers, by dish. */
    val saved = MutableStateFlow<Map<String, Leftover>>(emptyMap())

    override val leftovers: Flow<List<Leftover>> = saved.map { it.values.sortedBy { leftover -> leftover.goodUntil } }

    override suspend fun getLeftover(dishId: String): Leftover? = saved.value[dishId]

    override suspend fun save(leftover: Leftover) {
        saved.value += leftover.dishId to leftover
    }

    override suspend fun remove(dishId: String) {
        saved.value -= dishId
    }
}
