package com.tiop.core.data.share

import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.meal.PortionRules
import com.tiop.core.engine.normalize.LineScaler
import com.tiop.core.engine.share.Menu
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Default implementation for [MenuReader]. */
@Singleton
internal class MenuReaderImpl @Inject constructor(
    private val dishes: DishRepository,
    private val preferences: UserPreferencesRepository,
    private val portions: PortionRules,
    private val scaler: LineScaler,
) : MenuReader {
    override suspend fun menuOf(dishId: String, days: Int): Menu? = dishes.getRecipe(dishId)?.let { recipe ->
        val people = preferences.householdSize.first()
        val portion = portions.mealPortion(mealsPerDay = preferences.mealsPerDay.first(), sportDay = false)
        // The same quantities as the recipe page, for the days the dish covers.
        val factor = people * portion * days / recipe.dish.servings
        Menu(
            dishName = recipe.dish.name,
            people = people,
            days = days,
            lines = recipe.ingredients.map { scaler.scale(text = it.text, factor = factor) },
            steps = recipe.steps.map { it.text },
            link = recipe.origins.firstOrNull()?.url?.takeIf { it.isNotBlank() },
        )
    }
}
