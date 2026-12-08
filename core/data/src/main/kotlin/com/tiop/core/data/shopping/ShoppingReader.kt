package com.tiop.core.data.shopping

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** The shopping list of the week, from the dishes to cook in the plan. */
interface ShoppingReader {
    /**
     * The items of the week of [today]: the foods the dishes to cook from [today] on need, without those of the
     * fridge, then the items added by hand, each with what the user ticked and priced. Again after each change.
     */
    fun items(today: LocalDate): Flow<List<ShoppingItem>>

    /** Ticks the [item] of the week of [today], or not, [ticked]; a food bought goes into the fridge. */
    suspend fun tick(today: LocalDate, item: ShoppingItem, ticked: Boolean)

    /** Gives the [item] of the week of [today] its price [priceFcfa], or none when `null`. */
    suspend fun setPrice(today: LocalDate, item: ShoppingItem, priceFcfa: Int?)

    /** Adds to the week of [today] the item the user wrote, such as « 2 tas de tomates ». */
    suspend fun add(today: LocalDate, text: String)

    /** Removes the [item] added by hand from the week of [today]. */
    suspend fun remove(today: LocalDate, item: ShoppingItem)

    /** Sends each item of [items] ticked with a price to Cauri as a pending expense; returns how many were sent. */
    suspend fun sendToCauri(today: LocalDate, items: Collection<ShoppingItem>): Int
}
