package com.tiop.core.engine.nutrition

import com.tiop.core.engine.activity.DayActivity
import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientZone
import com.tiop.core.engine.model.NutrientZoneOverride
import com.tiop.core.engine.model.NutritionGoal
import com.tiop.core.engine.model.NutritionProfile
import com.tiop.core.engine.model.Sex
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

// Mifflin–St Jeor: 10 × weight in kg + 6.25 × height in cm − 5 × age, plus 5 for men and minus 161 for women.
private const val MSJ_WEIGHT = 10.0
private const val MSJ_HEIGHT = 6.25
private const val MSJ_AGE = 5.0
private const val MSJ_MEN = 5.0
private const val MSJ_WOMEN = -161.0

private const val ACTIVITY_SPORT_DAY = 1.55
private const val ACTIVITY_REST_DAY = 1.4

// With the active calories read, the resting energy is raised for daily life and digestion only, and the calories
// burned by moving are added on top.
private const val ACTIVITY_DAILY_LIFE = 1.2

// The energy zone keeps a width of ± 10 % around the energy the goal aims at.
private const val ENERGY_MARGIN = 0.10
private const val LOSE_FAT_ENERGY = 0.85
private const val GAIN_MUSCLE_ENERGY = 1.10

private const val KCAL_PER_GRAM_CARBOHYDRATES = 4.0
private const val KCAL_PER_GRAM_FAT = 9.0
private const val CARBOHYDRATES_MIN_SHARE = 0.45
private const val CARBOHYDRATES_MAX_SHARE = 0.60
private const val FAT_MIN_SHARE = 0.20
private const val FAT_MAX_SHARE = 0.35
private const val ADDED_SUGARS_MAX_SHARE = 0.10

private const val FIBRE_MIN = 25.0
private const val FIBRE_MAX = 70.0

// WHO: less than 5 g of salt a day.
private const val SALT_MAX = 5.0

// The reference adults of a partial profile.
private const val REFERENCE_MAN_KG = 70.0
private const val REFERENCE_MAN_CM = 170.0
private const val REFERENCE_WOMAN_KG = 60.0
private const val REFERENCE_WOMAN_CM = 160.0
private const val REFERENCE_AGE = 35

/** Default implementation for [DailyNeeds]. Public so that the app's Hilt modules can bind it. */
@Singleton
class DailyNeedsImpl @Inject constructor() : DailyNeeds {
    override fun targetEnergy(profile: NutritionProfile, date: LocalDate, activity: DayActivity?): Double? =
        basis(profile = profile, date = date, activity = activity)?.targetEnergy

    override fun basis(profile: NutritionProfile, date: LocalDate, activity: DayActivity?): NeedBasis? =
        profile.bodyFigures()?.let {
            basis(
                figures = it,
                effort = effortOf(profile = profile, date = date, activity = activity),
                goal = profile.goal,
            )
        }

    override fun zones(
        profile: NutritionProfile,
        date: LocalDate,
        activity: DayActivity?,
        overrides: Collection<NutrientZoneOverride>,
    ): Map<Nutrient, NutrientZone> {
        val computed = profile.bodyFigures()?.let { figures ->
            val effort = effortOf(profile = profile, date = date, activity = activity)
            computedZones(figures = figures, basis = basis(figures = figures, effort = effort, goal = profile.goal))
        }.orEmpty()
        val custom = if (profile.goal == NutritionGoal.Custom) {
            overrides.associate { it.nutrient to NutrientZone(min = it.min, max = it.max) }
        } else {
            emptyMap()
        }
        return computed + custom
    }

    override fun needsOf(
        profile: NutritionProfile,
        date: LocalDate,
        activity: DayActivity?,
        overrides: Collection<NutrientZoneOverride>,
    ): DayNeeds {
        // A partial profile counts as a reference adult of its sex, so that every figure gets a status; the needs say
        // so. The basis stays the user's own: it explains nothing that was guessed.
        val estimated = profile.bodyFigures() == null
        val counted = if (estimated) profile.withReferenceFigures() else profile
        return DayNeeds(
            zones = zones(profile = counted, date = date, activity = activity, overrides = overrides),
            basis = basis(profile = profile, date = date, activity = activity),
            sportDay = effortOf(profile = profile, date = date, activity = activity).sportDay,
            estimated = estimated,
        )
    }

    /** Returns the zones of every nutrient computed from the body [figures] and the figures of the day's [basis]. */
    private fun computedZones(figures: BodyFigures, basis: NeedBasis): Map<Nutrient, NutrientZone> {
        val energy = basis.targetEnergy
        return Nutrient.entries.associateWith { nutrient ->
            when (nutrient) {
                Nutrient.Energy -> NutrientZone(min = energy * (1 - ENERGY_MARGIN), max = energy * (1 + ENERGY_MARGIN))
                Nutrient.Protein -> NutrientZone(
                    min = basis.proteinPerKgMin * basis.weightKg,
                    max = basis.proteinPerKgMax * basis.weightKg,
                )
                Nutrient.Carbohydrates -> NutrientZone(
                    min = energy * CARBOHYDRATES_MIN_SHARE / KCAL_PER_GRAM_CARBOHYDRATES,
                    max = energy * CARBOHYDRATES_MAX_SHARE / KCAL_PER_GRAM_CARBOHYDRATES,
                )
                Nutrient.Fat -> NutrientZone(
                    min = energy * FAT_MIN_SHARE / KCAL_PER_GRAM_FAT,
                    max = energy * FAT_MAX_SHARE / KCAL_PER_GRAM_FAT,
                )
                Nutrient.Fibre -> NutrientZone(min = FIBRE_MIN, max = FIBRE_MAX)
                Nutrient.Salt -> NutrientZone(min = null, max = SALT_MAX)
                Nutrient.AddedSugars -> NutrientZone(
                    min = null,
                    max = energy * ADDED_SUGARS_MAX_SHARE / KCAL_PER_GRAM_CARBOHYDRATES,
                )
                Nutrient.Iron, Nutrient.Calcium, Nutrient.VitaminC, Nutrient.Potassium ->
                    referenceZone(nutrient = nutrient, sex = figures.sex, ageYears = figures.ageYears)
                        ?: NutrientZone(min = null, max = null)
            }
        }
    }

    /**
     * Returns the effort of the day: the active calories of the [activity] when read, else whether it is a sport day,
     * from the sessions read or, without them, from the usual sport days of the [profile]. Steps alone change nothing.
     */
    private fun effortOf(profile: NutritionProfile, date: LocalDate, activity: DayActivity?): DayEffort = DayEffort(
        sportDay = activity?.sessionEnds?.isNotEmpty() ?: profile.isSportDay(date),
        activeCalories = activity?.activeCalories,
    )

    /**
     * Returns the figures of a day from the body [figures]: the maintenance energy (Mifflin–St Jeor times the activity
     * of the day, or times daily life plus the active calories of the [effort]), the energy the [goal] aims at (15 %
     * lower to lose fat, 10 % higher to gain muscle) and the protein range per kilogram.
     */
    private fun basis(figures: BodyFigures, effort: DayEffort, goal: NutritionGoal): NeedBasis {
        val sexTerm = if (figures.sex == Sex.Male) MSJ_MEN else MSJ_WOMEN
        val restingEnergy = MSJ_WEIGHT * figures.weightKg + MSJ_HEIGHT * figures.heightCm -
            MSJ_AGE * figures.ageYears + sexTerm
        val sportDay = effort.sportDay
        val active = effort.activeCalories
        val activity = when {
            active != null -> ACTIVITY_DAILY_LIFE
            sportDay -> ACTIVITY_SPORT_DAY
            else -> ACTIVITY_REST_DAY
        }
        val maintenance = restingEnergy * activity + (active ?: 0.0)
        val protein = proteinPerKg(goal)
        return NeedBasis(
            restingEnergy = restingEnergy,
            sportDay = sportDay,
            activityFactor = activity,
            activeCalories = active,
            maintenanceEnergy = maintenance,
            targetEnergy = maintenance * when (goal) {
                NutritionGoal.LoseFat -> LOSE_FAT_ENERGY
                NutritionGoal.GainMuscle -> GAIN_MUSCLE_ENERGY
                NutritionGoal.Maintain, NutritionGoal.Custom -> 1.0
            },
            weightKg = figures.weightKg,
            proteinPerKgMin = protein.start,
            proteinPerKgMax = protein.endInclusive,
        )
    }
}

// Protein in grams per kg of body weight, from the lowest to the highest good amount.
private val ProteinMaintain = 1.2..2.2
private val ProteinLoseFat = 1.8..2.4
private val ProteinGainMuscle = 1.6..2.2

/** Returns the good protein range for the [goal], in grams per kg of body weight. */
private fun proteinPerKg(goal: NutritionGoal): ClosedFloatingPointRange<Double> = when (goal) {
    NutritionGoal.LoseFat -> ProteinLoseFat
    NutritionGoal.GainMuscle -> ProteinGainMuscle
    NutritionGoal.Maintain, NutritionGoal.Custom -> ProteinMaintain
}

/** Returns the body figures of this profile, or `null` while one of them is missing. */
private fun NutritionProfile.bodyFigures(): BodyFigures? {
    // Weight and height go together so that the last check stays readable.
    val size = if (weightKg != null && heightCm != null) weightKg to heightCm else null
    val age = ageYears
    val sex = sex
    return if (size != null && age != null && sex != null) {
        BodyFigures(weightKg = size.first, heightCm = size.second, ageYears = age, sex = sex)
    } else {
        null
    }
}

/**
 * Returns this profile with what it lacks taken from a reference adult of 35 years: a woman of 60 kg and 160 cm, or a
 * man of 70 kg and 170 cm, a man when the sex is unknown.
 */
private fun NutritionProfile.withReferenceFigures(): NutritionProfile {
    val counted = sex ?: Sex.Male
    val woman = counted == Sex.Female
    return copy(
        sex = counted,
        weightKg = weightKg ?: if (woman) REFERENCE_WOMAN_KG else REFERENCE_MAN_KG,
        heightCm = heightCm ?: if (woman) REFERENCE_WOMAN_CM else REFERENCE_MAN_CM,
        ageYears = ageYears ?: REFERENCE_AGE,
    )
}

/** Returns whether the user does sport on [date]. */
private fun NutritionProfile.isSportDay(date: LocalDate): Boolean = date.dayOfWeek in sportDays
