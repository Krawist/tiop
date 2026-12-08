package com.tiop.core.data.health

import java.time.Instant

/**
 * A weight measured and recorded in Samsung Health.
 *
 * @property kilograms The weight, in kilograms.
 * @property measuredAt When it was measured.
 */
data class MeasuredWeight(val kilograms: Double, val measuredAt: Instant)
