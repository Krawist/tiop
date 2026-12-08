package com.tiop.feature.recipes.pantry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.data.pantry.PantryFinder
import com.tiop.core.data.pantry.PantryRepository
import com.tiop.core.engine.pantry.PantryGroup
import com.tiop.core.engine.pantry.PantryItem
import com.tiop.core.engine.pantry.PantryRules
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

/**
 * « Ton frigo »: the foods there or not, by group, ticked one by one or all at once from what the user says. Tiop
 * never counts quantities.
 */
@HiltViewModel
internal class PantryViewModel @Inject constructor(
    private val pantry: PantryRepository,
    private val finder: PantryFinder,
    ingredients: IngredientRepository,
    rules: PantryRules,
) : ViewModel() {
    private val ask = MutableStateFlow("")
    private val heard = MutableStateFlow<Pair<String, Int>?>(null)

    private val shelves = pantry.items.map { items ->
        val groups = ingredients.getAll(items.map { it.ingredientId }).associate { it.id to rules.groupOf(it.category) }
        val byGroup = items.groupBy { groups[it.ingredientId] ?: PantryGroup.Other }
        PantryGroup.entries.mapNotNull { group -> byGroup[group]?.let { PantryShelf(group = group, items = it) } }
    }

    /** « Ton frigo »; loading until the foods are read. */
    val uiState: StateFlow<PantryUiState> = combine(shelves, ask, heard) { found, typed, said ->
        PantryUiState(loading = false, shelves = found, ask = typed, heard = said?.first, found = said?.second ?: 0)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        PantryUiState(loading = true, shelves = emptyList(), ask = "", heard = null, found = 0),
    )

    /** Puts the usual foods in an empty « Ton frigo », unticked, so that the user has something to tick. */
    fun onSeed(labels: Collection<String>) {
        viewModelScope.launch {
            if (pantry.items.first().isEmpty()) {
                pantry.save(
                    labels.mapNotNull { label ->
                        finder.foodsIn(label).firstOrNull()?.let {
                            PantryItem(ingredientId = it.ingredientId, label = label, present = false)
                        }
                    },
                )
            }
        }
    }

    /** Marks the [item] there when it was not, and gone when it was. */
    fun onToggle(item: PantryItem) {
        viewModelScope.launch { pantry.setPresent(ingredientIds = listOf(item.ingredientId), present = !item.present) }
    }

    /** Keeps what the user types, before it is read. */
    fun onAskChange(text: String) {
        ask.value = text
    }

    /**
     * Reads what the user said or typed ([text]), and ticks every food found in it, adding the ones « Ton frigo » did
     * not have yet under the words the user used.
     */
    fun onSay(text: String) {
        viewModelScope.launch {
            val foods = finder.foodsIn(text)
            val known = pantry.items.first().associateBy { it.ingredientId }
            pantry.save(
                foods.map { food ->
                    known[food.ingredientId]?.copy(present = true)
                        ?: PantryItem(ingredientId = food.ingredientId, label = food.label, present = true)
                },
            )
            heard.value = text to foods.size
            ask.value = ""
        }
    }
}
