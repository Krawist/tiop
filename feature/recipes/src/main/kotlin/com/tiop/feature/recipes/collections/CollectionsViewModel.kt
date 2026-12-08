package com.tiop.feature.recipes.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.collection.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

/** The collections of recipes: chosen as a filter in « Toutes les recettes », filled from the page of a recipe. */
@HiltViewModel
internal class CollectionsViewModel @Inject constructor(private val repository: CollectionRepository) : ViewModel() {
    private val selectedId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CollectionsUiState> = combine(repository.collections, selectedId) { collections, id ->
        CollectionsUiState(collections = collections, selected = collections.firstOrNull { it.id == id })
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        CollectionsUiState(collections = emptyList(), selected = null),
    )

    /** Shows only the dishes of the collection [id], or every dish when it is already chosen. */
    fun onSelect(id: String) {
        selectedId.value = id.takeUnless { it == selectedId.value }
    }

    /** Renames the collection chosen [name]; returns whether the name is not empty. */
    fun rename(name: String): Boolean = name.isNotBlank().also { valid ->
        selectedId.value?.takeIf {
            valid
        }?.let { id -> viewModelScope.launch { repository.rename(id = id, name = name) } }
    }

    /** Deletes the collection chosen; its recipes stay. */
    fun onDelete() {
        selectedId.value?.let { id -> viewModelScope.launch { repository.delete(id) } }
        selectedId.value = null
    }

    /** Puts the dish [dishId] into the [collectionIds], and out of the others. */
    fun onPlace(dishId: String, collectionIds: Set<String>) {
        viewModelScope.launch { repository.place(dishId = dishId, collectionIds = collectionIds) }
    }

    /** Creates the collection [name] holding the dish [dishId]; returns whether the name is not empty. */
    fun create(name: String, dishId: String): Boolean = name.isNotBlank().also { valid ->
        if (valid) {
            viewModelScope.launch {
                val id = repository.create(name)
                val current = uiState.value.collections.filter { dishId in it.dishIds }.map { it.id }.toSet()
                repository.place(dishId = dishId, collectionIds = current + id)
            }
        }
    }
}
