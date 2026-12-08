package com.tiop.core.data.nutrition

import com.tiop.core.engine.model.Nutrient
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Reads what the sheet of a nutrient explains: the user's need and where to find it. */
interface NutrientDetailsReader {
    /** The [NutrientDetails] of the [nutrient] on [date], again after each change of the profile. */
    fun details(nutrient: Nutrient, date: LocalDate): Flow<NutrientDetails>
}
