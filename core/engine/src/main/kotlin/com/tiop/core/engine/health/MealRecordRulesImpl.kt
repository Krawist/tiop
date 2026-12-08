package com.tiop.core.engine.health

import com.tiop.core.engine.meal.MealLog
import com.tiop.core.engine.meal.MealOrigin
import com.tiop.core.engine.model.Nutrient
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

private val LunchFrom: LocalTime = LocalTime.of(11, 0)
private val DinnerFrom: LocalTime = LocalTime.of(16, 0)
private val NightFrom: LocalTime = LocalTime.of(22, 0)
private val MorningFrom: LocalTime = LocalTime.of(4, 0)

/** Default implementation for [MealRecordRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class MealRecordRulesImpl @Inject constructor() : MealRecordRules {
    override fun recordOf(
        meal: MealLog,
        name: String,
        amounts: Map<Nutrient, Double?>,
        zone: ZoneId,
        version: Long,
    ): MealRecord {
        val eaten = meal.eatenAt.atZone(zone)
        return MealRecord(
            clientRecordId = meal.healthRecordId,
            version = version,
            name = name,
            eatenAt = meal.eatenAt,
            offset = eaten.offset,
            mealType = if (meal.origin == MealOrigin.Snack) MealType.Snack else typeAt(eaten.toLocalTime()),
            amounts = amounts.mapNotNull { (nutrient, amount) -> amount?.let { nutrient to it } }.toMap(),
        )
    }

    /** Returns the meal of the day eaten at [time]: breakfast, lunch, dinner, or a snack in the night. */
    private fun typeAt(time: LocalTime): MealType = when {
        time < MorningFrom || time >= NightFrom -> MealType.Snack
        time < LunchFrom -> MealType.Breakfast
        time < DinnerFrom -> MealType.Lunch
        else -> MealType.Dinner
    }
}
