package com.tiop.core.data.nutrition

import com.tiop.core.engine.model.Nutrient
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

/** A [NutrientDetailsReader] that gives what the test sets, whatever the nutrient, for other modules' tests. */
class FakeNutrientDetailsReader : NutrientDetailsReader {
    /** What [details] gives; `null` gives nothing yet. */
    val nutrientDetails = MutableStateFlow<NutrientDetails?>(null)

    override fun details(nutrient: Nutrient, date: LocalDate): Flow<NutrientDetails> = nutrientDetails.filterNotNull()
}
