package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import javax.inject.Inject
import javax.inject.Singleton

private val Essentials = listOf(Nutrient.Energy, Nutrient.Protein, Nutrient.Carbohydrates, Nutrient.Fat)

/** Default implementation for [NutritionAdviser]. */
@Singleton
class NutritionAdviserImpl @Inject constructor() : NutritionAdviser {
    override fun adviceOf(nutrition: PortionNutrition): NutritionAdvice {
        val statuses = nutrition.statuses.filterValues { it != null }
        // The excess the most above its zone is the most pressing: salt at twice the maximum before fat at 10 % above.
        val excess = statuses.filterValues { it == NutrientStatus.Excess }.keys.maxByOrNull { nutrient ->
            val max = nutrition.zones[nutrient]?.max
            val amount = nutrition.amounts[nutrient]
            if (max != null && amount != null && max > 0) amount / max else 0.0
        }
        val missing = Essentials.firstOrNull { statuses[it] == NutrientStatus.NotEnough }
        val low = Nutrient.entries.firstOrNull { it !in Essentials && statuses[it] == NutrientStatus.NotEnough }
        return when {
            statuses.isEmpty() -> NutritionAdvice.Unknown
            excess != null -> NutritionAdvice.Excess(excess)
            missing != null -> NutritionAdvice.MissingEssential(missing)
            low != null -> NutritionAdvice.LowDetail(low)
            else -> NutritionAdvice.Good
        }
    }
}
