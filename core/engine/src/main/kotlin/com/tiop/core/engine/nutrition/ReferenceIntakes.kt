package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.Sex

// Source: Dietary Reference Intakes of the US National Academies (Food and Nutrition Board), as summarised by the
// Office of Dietary Supplements of the NIH: the recommended intake (RDA, or AI for potassium) is the minimum, the
// tolerable upper intake level (UL) the maximum. Potassium has no UL. Values are for adults; a younger user gets the
// values of 19 to 50 years.
private const val IRON_UL = 45.0
private const val IRON_MEN = 8.0
private const val IRON_WOMEN_UNDER_51 = 18.0
private const val IRON_WOMEN_FROM_51 = 8.0
private const val CALCIUM = 1_000.0
private const val CALCIUM_OLDER = 1_200.0
private const val CALCIUM_UL_UNDER_51 = 2_500.0
private const val CALCIUM_UL_FROM_51 = 2_000.0
private const val VITAMIN_C_MEN = 90.0
private const val VITAMIN_C_WOMEN = 75.0
private const val VITAMIN_C_UL = 2_000.0
private const val POTASSIUM_MEN = 3_400.0
private const val POTASSIUM_WOMEN = 2_600.0

// Ages where the reference values change: women from 51 years, men from 71 years for calcium.
private const val AGE_51 = 51
private const val AGE_71 = 71

/**
 * Returns the good zone of a mineral or vitamin for one day, in milligrams, for the given [sex] and [ageYears], or
 * `null` for a [nutrient] that is not in the table.
 */
internal fun referenceZone(nutrient: Nutrient, sex: Sex, ageYears: Int): NutrientZone? = when (nutrient) {
    Nutrient.Iron -> NutrientZone(min = ironIntake(sex = sex, ageYears = ageYears), max = IRON_UL)
    Nutrient.Calcium -> NutrientZone(
        min = calciumIntake(sex = sex, ageYears = ageYears),
        max = if (ageYears < AGE_51) CALCIUM_UL_UNDER_51 else CALCIUM_UL_FROM_51,
    )
    Nutrient.VitaminC -> NutrientZone(
        min = if (sex == Sex.Male) VITAMIN_C_MEN else VITAMIN_C_WOMEN,
        max = VITAMIN_C_UL,
    )
    Nutrient.Potassium -> NutrientZone(min = if (sex == Sex.Male) POTASSIUM_MEN else POTASSIUM_WOMEN, max = null)
    else -> null
}

/** Returns the recommended iron intake in milligrams: women need more until 51 years. */
private fun ironIntake(sex: Sex, ageYears: Int): Double = when {
    sex == Sex.Male -> IRON_MEN
    ageYears < AGE_51 -> IRON_WOMEN_UNDER_51
    else -> IRON_WOMEN_FROM_51
}

/** Returns the recommended calcium intake in milligrams: it rises from 51 years for women and 71 years for men. */
private fun calciumIntake(sex: Sex, ageYears: Int): Double {
    val olderFrom = if (sex == Sex.Male) AGE_71 else AGE_51
    return if (ageYears < olderFrom) CALCIUM else CALCIUM_OLDER
}
