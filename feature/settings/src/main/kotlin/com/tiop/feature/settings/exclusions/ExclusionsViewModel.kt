package com.tiop.feature.settings.exclusions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.catalogue.ExclusionRepository
import com.tiop.core.data.catalogue.IngredientRepository
import com.tiop.core.engine.model.Ingredient
import com.tiop.core.engine.model.Preparation
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Keeps foods out of the dishes: searches the ingredients, excludes the ticked variants together, removes a food. */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ExclusionsViewModel @Inject constructor(
    private val ingredients: IngredientRepository,
    private val exclusions: ExclusionRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selection = MutableStateFlow(Selection(ids = emptySet(), rawOnly = false))

    // The search waits for the user to stop typing a moment before it runs.
    private val results = query.debounce(SEARCH_DELAY_MILLIS).mapLatest { text ->
        text.trim().takeIf {
            it.length >= MIN_QUERY
        }?.let { ingredients.search(text = it, limit = SEARCH_LIMIT) }.orEmpty()
    }

    private val groups = exclusions.exclusions.map { excluded ->
        excluded.groupBy { it.group to it.preparation }
            .map { (key, variants) ->
                ExclusionGroup(name = key.first, preparation = key.second, exclusions = variants)
            }
            .sortedBy { it.name.lowercase() }
    }

    val uiState: StateFlow<ExclusionsUiState> = combine(groups, query, results, selection) {
            groups,
            text,
            found,
            chosen,
        ->
        ExclusionsUiState(
            groups = groups,
            query = text,
            results = found,
            selected = chosen.ids.intersect(found.map { it.id }.toSet()),
            rawOnly = chosen.rawOnly,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        ExclusionsUiState(groups = null, query = "", results = emptyList(), selected = emptySet(), rawOnly = false),
    )

    /** Keeps what the user searches, as they type it; a new search starts with nothing ticked. */
    fun onQueryChange(text: String) {
        query.value = text
        selection.update { it.copy(ids = emptySet()) }
    }

    /** Ticks or unticks the variant [ingredient]. */
    fun onToggle(ingredient: Ingredient) {
        selection.update {
            it.copy(
                ids = if (ingredient.id in
                    it.ids
                ) {
                    it.ids - ingredient.id
                } else {
                    it.ids + ingredient.id
                },
            )
        }
    }

    /** Ticks every variant found, or unticks them all when they all were. */
    fun onToggleAll() {
        val found = uiState.value.results.map { it.id }.toSet()
        selection.update { it.copy(ids = if (it.ids.containsAll(found)) emptySet() else found) }
    }

    /** Keeps the ticked foods out only raw, or in every form. */
    fun onRawOnlyChange(rawOnly: Boolean) {
        selection.update { it.copy(rawOnly = rawOnly) }
    }

    /** Keeps the ticked variants out under the food the user searched, such as « Piment », then clears the search. */
    fun onExclude() {
        val state = uiState.value
        val group = state.query.trim().replaceFirstChar { it.uppercase() }
        val preparation = if (state.rawOnly) Preparation.Raw else null
        viewModelScope.launch {
            exclusions.add(ingredientIds = state.selected, preparation = preparation, group = group)
        }
        query.value = ""
        selection.value = Selection(ids = emptySet(), rawOnly = false)
    }

    /** Lets every variant of the food [group] back into the dishes. */
    fun onRemove(group: ExclusionGroup) {
        viewModelScope.launch { exclusions.remove(group.exclusions) }
    }

    /**
     * What the user ticked.
     *
     * @property ids Identifiers of the ticked ingredients.
     * @property rawOnly Whether they are kept out only raw.
     */
    private data class Selection(val ids: Set<String>, val rawOnly: Boolean)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val SEARCH_DELAY_MILLIS = 250L

        // A search needs two letters; it then shows every variant, which a food rarely has more than this.
        const val MIN_QUERY = 2
        const val SEARCH_LIMIT = 50
    }
}
