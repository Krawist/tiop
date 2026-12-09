package com.tiop.feature.today

import java.time.LocalDate

/**
 * A leftover as « Il te reste » lists it.
 *
 * @property name The name of its dish.
 * @property portions The portions left.
 * @property goodUntil The last day it can be eaten.
 */
internal data class LeftoverLine(val name: String, val portions: Double, val goodUntil: LocalDate)
