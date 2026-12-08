package com.tiop.core.engine.nutrition

/**
 * The effort of a day, as the needs see it.
 *
 * @property sportDay Whether it is a sport day.
 * @property activeCalories The calories burned by moving, read from Samsung Health; `null` when not read.
 */
internal data class DayEffort(val sportDay: Boolean, val activeCalories: Double?)
