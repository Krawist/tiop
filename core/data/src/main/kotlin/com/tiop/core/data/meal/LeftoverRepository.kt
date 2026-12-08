package com.tiop.core.data.meal

import com.tiop.core.engine.meal.Leftover
import kotlinx.coroutines.flow.Flow

/** What is left of the dishes the user cooked. */
interface LeftoverRepository {
    /** The leftovers, the first to spoil first, again after each change. */
    val leftovers: Flow<List<Leftover>>

    /** Returns the leftover of the dish [dishId], or `null` when there is none. */
    suspend fun getLeftover(dishId: String): Leftover?

    /** Saves the [leftover], replacing the one of the same dish. */
    suspend fun save(leftover: Leftover)

    /** Removes the leftover of the dish [dishId]. */
    suspend fun remove(dishId: String)
}
