package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import javax.inject.Inject
import javax.inject.Singleton

// What a meal should bring, the most telling first: a dish is praised or blamed for these.
private val Wanted = listOf(
    Nutrient.Protein,
    Nutrient.Fibre,
    Nutrient.Iron,
    Nutrient.Calcium,
    Nutrient.VitaminC,
    Nutrient.Potassium,
)

// What a meal can have too much of, the most harmful first.
private val Limited = listOf(Nutrient.Salt, Nutrient.AddedSugars, Nutrient.Fat, Nutrient.Energy)

/** Default implementation for [NutrientHighlights]. */
@Singleton
class NutrientHighlightsImpl @Inject constructor() : NutrientHighlights {
    override fun highlightsOf(nutrition: PortionNutrition): List<NutrientHighlight> {
        val statuses = nutrition.statuses
        val good = Wanted.firstOrNull { statuses[it] == NutrientStatus.Good }
        // An excess matters more than a lack: a salty dish is said salty before it is said poor in iron.
        val excess = Limited.firstOrNull { statuses[it] == NutrientStatus.Excess }
        val lacking = Wanted.firstOrNull { statuses[it] == NutrientStatus.NotEnough }
        return listOfNotNull(
            good?.let { NutrientHighlight(nutrient = it, status = NutrientStatus.Good) },
            excess?.let { NutrientHighlight(nutrient = it, status = NutrientStatus.Excess) }
                ?: lacking?.let { NutrientHighlight(nutrient = it, status = NutrientStatus.NotEnough) },
        )
    }
}
