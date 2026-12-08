package com.tiop.core.data.place

import java.time.LocalDate

/**
 * A dish of a place with the last price paid for it.
 *
 * @property dishId The dish.
 * @property name Its name.
 * @property priceFcfa The last price paid, in CFA francs.
 * @property date When it was paid.
 */
data class PricedDish(val dishId: String, val name: String, val priceFcfa: Int, val date: LocalDate)
