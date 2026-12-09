package com.tiop.feature.history.done

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.meal.WeekReview
import com.tiop.core.data.preferences.UserPreferencesRepository
import com.tiop.core.engine.week.BalanceRules
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Navigation keeps the argument of [com.tiop.feature.history.MealDoneRoute] under the name of its property.
private const val DISH_ID_KEY = "dishId"

/** « Bien joué »: reads the dish just logged, what it brings, and the green vegetables of the week. */
@HiltViewModel
internal class MealDoneViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    dishes: DishRepository,
    ingredients: IngredientRepository,
    balance: BalanceRules,
    week: WeekReview,
    preferences: UserPreferencesRepository,
) : ViewModel() {
    private val state = MutableStateFlow(MealDoneUiState())
    val uiState: StateFlow<MealDoneUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            val recipe = savedStateHandle.get<String>(DISH_ID_KEY)?.let { dishes.getRecipe(it) }
            val known = recipe?.let { found ->
                ingredients.getAll(found.ingredients.mapNotNull { it.ingredientId }).associateBy { it.id }
            }.orEmpty()
            val meal = recipe?.let { balance.balanceOf(lines = it.ingredients, ingredients = known) }
            state.value = MealDoneUiState(
                firstName = preferences.firstName.first()?.takeIf { it.isNotBlank() },
                dishName = recipe?.dish?.name,
                green = meal?.green ?: false,
                protein = meal?.protein ?: false,
                weekGreen = week.state.first().mealsWithGreen,
            )
        }
    }
}
