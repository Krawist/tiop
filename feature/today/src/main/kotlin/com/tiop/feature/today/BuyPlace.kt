package com.tiop.feature.today

import com.tiop.core.engine.place.Place

/**
 * Where to buy a suggested dish.
 *
 * @property place The place.
 * @property priceFcfa The last price paid for the dish there, in CFA francs.
 * @property visits How many meals the user bought there.
 */
internal data class BuyPlace(val place: Place, val priceFcfa: Int, val visits: Int)
