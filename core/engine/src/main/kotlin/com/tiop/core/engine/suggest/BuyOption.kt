package com.tiop.core.engine.suggest

/**
 * A dish the user can buy now, at a place where they bought it before.
 *
 * @property dishId The dish.
 * @property placeId The place that sells it.
 * @property priceFcfa The last price paid for it there, in CFA francs.
 */
data class BuyOption(val dishId: String, val placeId: String, val priceFcfa: Int)
