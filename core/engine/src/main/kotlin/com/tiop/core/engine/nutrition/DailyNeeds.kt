package com.tiop.core.engine.nutrition

import com.tiop.core.engine.activity.DayActivity
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionProfile
import java.time.LocalDate

/** The daily needs of the user: how much of each nutrient is good to eat on a given day. */
interface DailyNeeds {
    /**
     * Reads the [profile] and the [activity] read for the day, and returns the energy the user's goal aims at on
     * [date], in kilocalories: the maintenance energy, lowered to lose fat or raised to gain muscle. Returns `null`
     * while weight, height, age or sex is missing.
     */
    fun targetEnergy(profile: NutritionProfile, date: LocalDate, activity: DayActivity?): Double?

    /**
     * Reads the [profile] and the [activity] read for the day, and returns the figures its needs on [date] are
     * computed from, or `null` while weight, height, age or sex is missing. The active calories read replace the
     * factor of the sport days; a session without calories makes a sport day; without [activity], the usual sport
     * days of the profile apply.
     */
    fun basis(profile: NutritionProfile, date: LocalDate, activity: DayActivity?): NeedBasis?

    /**
     * Reads the [profile], the [date], the [activity] read for it and the zones the user set by hand, and creates the
     * good zone of every [Nutrient] for that day. The zones set by hand only apply under the Custom goal, each to its
     * nutrient; the other nutrients then keep the zones of the Maintain goal. Without weight, height, age or sex, only
     * the zones set by hand are returned: a missing zone means its status is unknown.
     */
    fun zones(
        profile: NutritionProfile,
        date: LocalDate,
        activity: DayActivity?,
        overrides: Collection<NutrientZoneOverride>,
    ): Map<Nutrient, NutrientZone>

    /**
     * Reads the [profile], the [activity] read for [date] and the zones set by hand in [overrides], and creates the
     * [DayNeeds] of that day: its zones, the figures they come from, and whether it is a sport day.
     */
    fun needsOf(
        profile: NutritionProfile,
        date: LocalDate,
        activity: DayActivity?,
        overrides: Collection<NutrientZoneOverride>,
    ): DayNeeds
}
