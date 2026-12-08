package com.tiop.feature.recipes.adapt

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.adapt.RecipeAdaptation
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Navigation keeps the argument of [com.tiop.feature.recipes.RecipeRoute] under the name of its property.
private const val DISH_ID_KEY = "dishId"

/** « Adapter avec l'IA » on the page of a recipe: the wish of the user, then the recipe the model rewrote. */
@HiltViewModel
internal class AdaptViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val adaptation: RecipeAdaptation,
) : ViewModel() {
    private val dishId = checkNotNull(savedStateHandle.get<String>(DISH_ID_KEY)) { "No dish to adapt" }
    private val state = MutableStateFlow(AdaptUiState(wish = "", running = false, outcome = null))

    val uiState: StateFlow<AdaptUiState> = state.asStateFlow()

    /** Keeps the wish the user types. */
    fun onWishChange(text: String) {
        state.update { it.copy(wish = text) }
    }

    /** Asks the model to rewrite the recipe for the [wish], or for the one typed when none is given. */
    fun onAdapt(wish: String = state.value.wish) {
        if (wish.isNotBlank() && !state.value.running) {
            state.update { it.copy(wish = wish, running = true, outcome = null) }
            viewModelScope.launch {
                val outcome = adaptation.propose(dishId = dishId, wish = wish)
                state.update { it.copy(running = false, outcome = outcome) }
            }
        }
    }
}
