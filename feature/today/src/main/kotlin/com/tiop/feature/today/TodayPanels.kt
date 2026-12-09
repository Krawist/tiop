package com.tiop.feature.today

import com.tiop.core.data.pantry.QuickDish
import com.tiop.core.engine.tip.NutritionTip

/**
 * The parts of « Aujourd'hui » below the week.
 *
 * @property quick The dishes of « Vite fait », those the fridge has the most of first.
 * @property nearby The two nearest places of the user's map with a dish to buy; empty without places.
 * @property tip The tip of « Le savais-tu ? »; `null` while it is chosen.
 * @property energyToday The kilocalories of the meals logged today; `null` when unknown or before the first meal.
 */
internal data class TodayPanels(
    val quick: List<QuickDish>,
    val nearby: List<NearbyDish>,
    val tip: NutritionTip?,
    val energyToday: Double?,
)
