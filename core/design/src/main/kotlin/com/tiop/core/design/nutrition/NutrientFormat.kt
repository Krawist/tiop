package com.tiop.core.design.nutrition

import com.tiop.core.engine.model.NutrientZone
import java.text.NumberFormat
import java.util.Locale

// The bar ends 20 % past the maximum, or at 1.8 times the minimum when there is no useful maximum.
private const val SCALE_PAST_MAX = 1.2
private const val SCALE_PAST_MIN = 1.8

// Small amounts keep one decimal (« 6,2 g » of salt); from 10 on, they are rounded (« 78 g »).
private const val DECIMALS_BELOW = 10.0

/** Writes [amount] in [locale], such as « 2 280 » or « 6,2 » in French. */
internal fun formatAmount(amount: Double, locale: Locale): String {
    val format = NumberFormat.getNumberInstance(locale)
    format.maximumFractionDigits = if (amount < DECIMALS_BELOW) 1 else 0
    return format.format(amount)
}

/**
 * Returns where the good [zone] and the [amount] are drawn on a bar, or `null` when the zone has no bound to set the
 * scale. The bar of a nutrient to [limit] starts its zone at zero.
 */
internal fun barFractions(amount: Double?, zone: NutrientZone, limit: Boolean): BarFractions? {
    val scale = zone.max?.times(SCALE_PAST_MAX) ?: zone.min?.times(SCALE_PAST_MIN)
    return scale?.takeIf { it > 0 }?.let {
        BarFractions(
            zoneStart = if (limit) 0f else fraction(value = zone.min ?: 0.0, scale = it),
            zoneEnd = fraction(value = zone.max ?: it, scale = it),
            fill = fraction(value = amount ?: 0.0, scale = it),
        )
    }
}

/** Returns [value] as a fraction of [scale], kept between 0 and 1 so that an excess fills the whole bar. */
private fun fraction(value: Double, scale: Double): Float = (value / scale).toFloat().coerceIn(0f, 1f)
