package com.tiop.core.data.pantry

import com.tiop.core.data.nutrition.MealPortions
import com.tiop.core.engine.nutrition.DishNutrition
import com.tiop.core.engine.nutrition.PortionNutritionRules
import com.tiop.core.engine.pantry.PantryRules
import com.tiop.core.engine.recipe.RecipeHighlightRules
import com.tiop.core.engine.week.BalanceRules
import javax.inject.Inject

/**
 * The rules [RecipeInsightReaderImpl] uses, held together.
 *
 * @property pantry Counts what the fridge lacks.
 * @property nutrition Computes the facts of a portion.
 * @property portions Compares them with the needs of the day.
 * @property balance Tells green vegetables and protein.
 * @property highlights Chooses what stands out.
 * @property mealPortions Gives the size of the user's portion.
 */
internal class RecipeInsightRules @Inject constructor(
    val pantry: PantryRules,
    val nutrition: DishNutrition,
    val portions: PortionNutritionRules,
    val balance: BalanceRules,
    val highlights: RecipeHighlightRules,
    val mealPortions: MealPortions,
)
