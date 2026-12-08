package com.tiop.core.design.nutrition

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.tiop.core.design.R

/**
 * Unit in which a nutrient is shown.
 *
 * @property symbol Short form shown after the amount, such as « g ».
 * @property spoken Long form read by TalkBack, such as « 78 grammes ».
 */
enum class NutrientUnit(@param:StringRes val symbol: Int, @param:PluralsRes val spoken: Int) {
    Kilocalorie(symbol = R.string.unit_kilocalorie, spoken = R.plurals.unit_kilocalorie_spoken),
    Gram(symbol = R.string.unit_gram, spoken = R.plurals.unit_gram_spoken),
    Milligram(symbol = R.string.unit_milligram, spoken = R.plurals.unit_milligram_spoken),
}
