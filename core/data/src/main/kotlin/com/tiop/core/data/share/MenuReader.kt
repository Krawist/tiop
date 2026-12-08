package com.tiop.core.data.share

import com.tiop.core.engine.share.Menu

/** Prepares the menu of a dish to send to the person who cooks it. */
interface MenuReader {
    /**
     * Returns the [Menu] of the dish [dishId] for the household, each person eating one portion of the user's size,
     * for [days] days; `null` when there is no such dish.
     */
    suspend fun menuOf(dishId: String, days: Int): Menu?
}
