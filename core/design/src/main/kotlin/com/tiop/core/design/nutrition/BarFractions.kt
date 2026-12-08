package com.tiop.core.design.nutrition

/**
 * Where the parts of a [TiopNutrientBar] are drawn, as fractions of its width, from 0 to 1.
 *
 * @property zoneStart Start of the good zone band.
 * @property zoneEnd End of the good zone band.
 * @property fill End of the fill, which starts at 0.
 */
internal data class BarFractions(val zoneStart: Float, val zoneEnd: Float, val fill: Float)
