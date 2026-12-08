package com.tiop.core.engine.place

import java.time.LocalDate

/**
 * The last price paid for a dish at a place.
 *
 * @property dishId The dish.
 * @property priceFcfa What it cost, in CFA francs.
 * @property date When it was paid.
 */
data class DishPrice(val dishId: String, val priceFcfa: Int, val date: LocalDate)
