package com.tiop.feature.recipes.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.DishRepository
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.nutrition.NeedsReader
import com.tiop.core.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MIN_PEOPLE = 1
private const val MAX_PEOPLE = 20
private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DISH_ID_KEY = "dishId"

/**
 * The page of one recipe: its quantities for the people chosen, the household at first, and what one portion of the
 * user brings to their day.
 */
@HiltViewModel
internal class RecipeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val dishes: DishRepository,
    needs: NeedsReader,
    preferences: UserPreferencesRepository,
    exclusions: ExclusionRepository,
    private val rules: RecipeRules,
) : ViewModel() {
    // Navigation keeps the argument of [RecipeRoute] under the name of its property. Read by its key rather than with
    // `toRoute`, which needs the Android classes that the JVM tests do not have.
    private val dishId = checkNotNull(savedStateHandle.get<String>(DISH_ID_KEY)) { "No dish to show" }
    private val chosenPeople = MutableStateFlow<Int?>(null)
    private val keptNow = MutableStateFlow(false)

    private val loaded = flow {
        val recipe = dishes.getRecipe(dishId)?.takeUnless { it.dish.userRemoved }
        emit(recipe?.let { it to rules.ingredientsOf(it) })
    }

    private val household = combine(preferences.mealsPerDay, preferences.householdSize, chosenPeople) {
            meals,
            size,
            chosen,
        ->
        Household(mealsPerDay = meals, people = chosen ?: size)
    }

    private val kept = exclusions.exclusions.map { excluded ->
        excluded.map { it.group }.filter { it.isNotEmpty() }.distinct()
    }

    /** The recipe page; `null` while it loads. */
    val uiState: StateFlow<RecipeUiState?> =
        combine(loaded, needs.needsToday, household, kept, keptNow) {
                recipe,
                today,
                home,
                groups,
                keptByUser,
            ->
            recipe?.let { (dish, ingredients) ->
                RecipeUiState.Shown(
                    rules.detailOf(
                        recipe = dish,
                        ingredients = ingredients,
                        needs = today,
                        household = home,
                    ).let { it.copy(kept = groups, discovered = it.discovered && !keptByUser) },
                )
            } ?: RecipeUiState.Missing
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** Cooks for one person less, down to one. */
    fun onFewerPeople() {
        chosenPeople.update { ((it ?: shownPeople()) - 1).coerceAtLeast(MIN_PEOPLE) }
    }

    /** Cooks for one person more, up to twenty. */
    fun onMorePeople() {
        chosenPeople.update { ((it ?: shownPeople()) + 1).coerceAtMost(MAX_PEOPLE) }
    }

    /** « Garder la recette », or the cooking started: a recipe discovered joins the user's recipes. */
    fun onKeep() {
        keptNow.value = true
        viewModelScope.launch { dishes.keep(dishId) }
    }

    /** Returns how many people the page shows the quantities for, one before it is shown. */
    private fun shownPeople(): Int = (uiState.value as? RecipeUiState.Shown)?.detail?.people ?: MIN_PEOPLE
}
