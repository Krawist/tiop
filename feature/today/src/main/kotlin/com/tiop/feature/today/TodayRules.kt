package com.tiop.feature.today

import com.tiop.core.engine.nutrition.NutrientHighlights
import com.tiop.core.engine.place.PlaceRules
import com.tiop.core.engine.tip.TipRules
import com.tiop.core.engine.week.WeekJudge
import javax.inject.Inject

/**
 * The rules « Aujourd'hui » applies, together.
 *
 * @property judge Tells how balanced each day of the week was.
 * @property highlights Chooses the nutrients shown beside the dish of the day.
 * @property places Tells how far the places to eat are.
 * @property tips Chooses the tip of « Le savais-tu ? ».
 */
internal class TodayRules @Inject constructor(
    val judge: WeekJudge,
    val highlights: NutrientHighlights,
    val places: PlaceRules,
    val tips: TipRules,
)
