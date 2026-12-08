package com.tiop.feature.settings.health

import com.tiop.core.engine.model.Nutrient

/** A sheet opened from « Santé et nutrition ». */
internal sealed interface HealthSheet {
    /** The entry of the weight. */
    data object Weight : HealthSheet

    /** The entry of the height. */
    data object Height : HealthSheet

    /** The entry of the age. */
    data object Age : HealthSheet

    /** The choice of the goal. */
    data object Goal : HealthSheet

    /** The choice of the sex. */
    data object Sex : HealthSheet

    /** The choice of the sport days. */
    data object Sport : HealthSheet

    /**
     * How the need of one nutrient is computed.
     *
     * @property nutrient The nutrient whose need is explained.
     */
    data class Need(val nutrient: Nutrient) : HealthSheet
}
