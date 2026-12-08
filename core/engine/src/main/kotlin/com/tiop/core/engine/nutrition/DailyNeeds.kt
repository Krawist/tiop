package com.tiop.core.engine.nutrition

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionProfile
import java.time.LocalDate

/** The daily needs of the user: how much of each nutrient is good to eat on a given day. */
interface DailyNeeds {
    /**
     * Reads the [profile] and returns the energy the user's goal aims at on [date], in kilocalories: the maintenance
     * energy, lowered to lose fat or raised to gain muscle. Returns `null` while weight, height, age or sex is missing.
     */
    fun targetEnergy(profile: NutritionProfile, date: LocalDate): Double?

    /**
     * Reads the [profile] and returns the figures its needs on [date] are computed from, or `null` while weight,
     * height, age or sex is missing.
     */
    fun basis(profile: NutritionProfile, date: LocalDate): NeedBasis?

    /**
     * Reads the [profile], the [date] and the zones the user set by hand, and creates the good zone of every
     * [Nutrient] for that day. The zones set by hand only apply under the Custom goal, each to its nutrient; the other
     * nutrients then keep the zones of the Maintain goal. Without weight, height, age or sex, only the zones set by
     * hand are returned: a missing zone means its status is unknown.
     */
    fun zones(
        profile: NutritionProfile,
        date: LocalDate,
        overrides: Collection<NutrientZoneOverride>,
    ): Map<Nutrient, NutrientZone>
}
