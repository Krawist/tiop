package com.tiop.core.engine.recipe

import com.tiop.core.engine.model.Nutrient
import com.tiop.core.engine.model.NutrientStatus
import com.tiop.core.engine.nutrition.PortionNutrition
import com.tiop.core.engine.week.MealBalance
import javax.inject.Inject
import javax.inject.Singleton

// A recipe made in this many minutes or less is quick.
private const val QUICK_MINUTES = 20

/** Default implementation for [RecipeHighlightRules]. Public so that the app's Hilt modules can bind it. */
@Singleton
class RecipeHighlightRulesImpl @Inject constructor() : RecipeHighlightRules {
    // A warning comes first, then what the recipe brings, then its time; a slow recipe without vegetables says so,
    // when its nutrition is known.
    override fun highlightOf(nutrition: PortionNutrition, balance: MealBalance, minutes: Int?): RecipeHighlight? =
        when {
            nutrition.statuses[Nutrient.Fat] == NutrientStatus.Excess -> RecipeHighlight.MuchFat
            nutrition.statuses[Nutrient.Protein] == NutrientStatus.Good -> RecipeHighlight.GoodProtein
            balance.green -> RecipeHighlight.GoodVegetables
            minutes != null && minutes <= QUICK_MINUTES -> RecipeHighlight.Quick
            nutrition.amounts[Nutrient.Energy] != null -> RecipeHighlight.FewVegetables
            else -> null
        }
}
