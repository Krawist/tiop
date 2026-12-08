package com.tiop.feature.today

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.cauri.CauriExpenses
import com.tiop.core.data.cauri.CauriLink
import com.tiop.core.data.meal.LeftoverRepository
import com.tiop.core.data.place.PlaceReader
import javax.inject.Inject

/**
 * The stores « Aujourd'hui » reads, together.
 *
 * @property dishes The dishes, for their names.
 * @property leftovers What is left of the dishes cooked.
 * @property places The places to eat, where a dish to buy is sold.
 * @property expenses The food expenses of Cauri to ask about.
 * @property cauri The link with Cauri, which « J'y vais » sends the expense through.
 */
internal class TodayStores @Inject constructor(
    val dishes: DishRepository,
    val leftovers: LeftoverRepository,
    val places: PlaceReader,
    val expenses: CauriExpenses,
    val cauri: CauriLink,
)
