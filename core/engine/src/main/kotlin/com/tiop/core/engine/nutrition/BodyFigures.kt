package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Sex

/**
 * The body figures the needs are computed from, all known.
 *
 * @property weightKg Body weight in kilograms.
 * @property heightCm Height in centimetres.
 * @property ageYears Age in years.
 * @property sex Sex the needs are computed for.
 */
internal data class BodyFigures(val weightKg: Double, val heightCm: Double, val ageYears: Int, val sex: Sex)
