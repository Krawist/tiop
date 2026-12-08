package com.tiop.core.engine.normalize

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

// Below this, a quantity shows as a whole number and a fraction a cook measures; above it, as a whole number.
private const val FRACTION_LIMIT = 10.0

// Grams round to 5 from this weight, to 1 below it.
private const val GRAMS_ROUNDING_FROM = 20.0
private const val GRAMS_STEP = 5

// The fractions a cook measures, and how each is written.
private val Fractions = listOf(
    0.0 to "",
    0.25 to "¼",
    1.0 / 3 to "⅓",
    0.5 to "½",
    2.0 / 3 to "⅔",
    0.75 to "¾",
    1.0 to "",
)

/** Default implementation for [LineScaler]. */
@Singleton
class LineScalerImpl @Inject constructor() : LineScaler {
    override fun scale(text: String, factor: Double): ScaledLine {
        val parsed = parseLine(text)
        val quantity = parsed.quantity
        return ScaledLine(
            name = (parsed.wording.takeIf { it.isNotEmpty() } ?: text.trim()).replaceFirstChar { it.uppercase() },
            amount = quantity?.let { value ->
                val scaled = value * factor
                val number = if (parsed.unit?.kind == UnitKind.Mass && parsed.unit.amount == 1.0) {
                    grams(scaled)
                } else {
                    readable(scaled)
                }
                val unit = parsed.unit
                val word = parsed.unitWord?.let {
                    if (unit ==
                        null
                    ) {
                        it
                    } else {
                        numbered(word = it, unit = unit, value = scaled)
                    }
                }
                listOfNotNull(number, word).joinToString(" ")
            },
        )
    }

    /**
     * Returns the unit [word] in the number that [value] asks: singular for one or less, such as « 1 can », plural
     * above, such as « 3 cans ». A form the [unit] does not know keeps the word as written.
     */
    private fun numbered(word: String, unit: MeasureUnit, value: Double): String {
        val lower = word.lowercase()
        val head = lower.substringBefore(' ')
        val rest = lower.removePrefix(head)
        val forms = if (value <= 1.0) {
            listOf(head.removeSuffix("es"), head.removeSuffix("s"))
        } else {
            listOf(head + "s", head + "es")
        }
        return forms.map { it + rest }.firstOrNull { it != lower && it in unit.names } ?: word
    }

    /** Returns [value] grams rounded to 5, or to 1 below 20 g, never 0 for a quantity there is. */
    private fun grams(value: Double): String {
        val rounded = if (value >= GRAMS_ROUNDING_FROM) {
            (value / GRAMS_STEP).roundToInt() * GRAMS_STEP
        } else {
            value.roundToInt()
        }
        return rounded.coerceAtLeast(1).toString()
    }

    /**
     * Returns [value] as a cook reads it: « 1 ½ » or « ⅓ » below 10, a whole number above; a quarter for a quantity
     * too small to round to anything.
     */
    private fun readable(value: Double): String = if (value >= FRACTION_LIMIT) {
        value.roundToInt().toString()
    } else {
        val whole = floor(value).toInt()
        val (fraction, glyph) = Fractions.minBy { abs(it.first - (value - whole)) }
        val units = whole + fraction.toInt()
        when {
            units == 0 && glyph.isEmpty() -> Fractions[1].second
            units == 0 -> glyph
            glyph.isEmpty() -> units.toString()
            else -> "$units $glyph"
        }
    }
}
