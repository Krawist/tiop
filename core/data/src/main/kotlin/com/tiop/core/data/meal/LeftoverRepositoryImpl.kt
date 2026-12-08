package com.tiop.core.data.meal

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.LeftoverDao
import com.tiop.core.data.database.entity.LeftoverEntity
import com.tiop.core.engine.meal.Leftover
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [LeftoverRepository], on Room. */
@Singleton
internal class LeftoverRepositoryImpl @Inject constructor(private val dao: LeftoverDao) : LeftoverRepository {
    override val leftovers: Flow<List<Leftover>> =
        dao.observe(LOCAL_USER_ID).map { leftovers -> leftovers.map { it.toLeftover() } }

    override suspend fun getLeftover(dishId: String): Leftover? =
        dao.get(userId = LOCAL_USER_ID, dishId = dishId)?.toLeftover()

    override suspend fun save(leftover: Leftover) {
        dao.save(
            LeftoverEntity(
                userId = LOCAL_USER_ID,
                dishId = leftover.dishId,
                portions = leftover.portions,
                goodUntil = leftover.goodUntil,
            ),
        )
    }

    override suspend fun remove(dishId: String) {
        dao.delete(userId = LOCAL_USER_ID, dishId = dishId)
    }
}

/** Reads this stored leftover and creates its [Leftover]. */
private fun LeftoverEntity.toLeftover() = Leftover(dishId = dishId, portions = portions, goodUntil = goodUntil)
