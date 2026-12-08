package com.tiop.feature.today.shopping

import com.tiop.core.data.shopping.ShoppingItem

/**
 * What « Courses » shows.
 *
 * @property items The items of the week, the market first.
 * @property adding What the user types to add an item.
 * @property cauriConnected Whether « Envoyer à Cauri » can send the items bought.
 * @property sent How many expenses the last send gave Cauri; `null` before any.
 * @property editing The key of the item whose sheet is open; `null` when none is.
 */
internal data class ShoppingUiState(
    val items: List<ShoppingItem>,
    val adding: String,
    val cauriConnected: Boolean,
    val sent: Int?,
    val editing: String?,
)
