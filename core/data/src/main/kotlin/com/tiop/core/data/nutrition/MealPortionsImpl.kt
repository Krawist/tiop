package com.tiop.core.data.nutrition

import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.meal.PortionRules
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Default implementation for [MealPortions]. */
@Singleton
internal class MealPortionsImpl @Inject constructor(
    private val preferences: UserPreferencesRepository,
    private val needs: NeedsReader,
    private val rules: PortionRules,
) : MealPortions {
    override suspend fun standardPortions(userPortions: Double, date: LocalDate): Double {
        // The activity read from Samsung Health, when it counts, says whether it is a sport day.
        val sportDay = needs.needsOn(date).first().sportDay
        return userPortions * rules.mealPortion(mealsPerDay = preferences.mealsPerDay.first(), sportDay = sportDay)
    }
}
