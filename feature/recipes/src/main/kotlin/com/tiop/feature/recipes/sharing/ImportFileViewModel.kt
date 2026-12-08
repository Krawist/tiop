package com.tiop.feature.recipes.sharing

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.share.SharedFiles
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Navigation keeps the argument of [com.tiop.feature.recipes.ImportFileRoute] under the name of its property.
private const val URI_KEY = "uri"

// The keys of the collections and places, beside the dish IDs, in the set of what the user keeps.
private const val COLLECTION = "collection:"
private const val PLACE = "place:"

/** « Un partage »: reads the Tiop file a friend sent, lets the user choose what to keep, then imports it. */
@HiltViewModel
internal class ImportFileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val files: SharedFiles,
    reader: SharedFileReader,
) : ViewModel() {
    private val state =
        MutableStateFlow(ImportFileUiState(loading = true, bundle = null, chosen = emptySet(), added = null))

    val uiState: StateFlow<ImportFileUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            val bundle = savedStateHandle.get<String>(URI_KEY)?.let { reader.read(it) }?.let(files::read)
            // Everything is kept at first: the user takes out what they do not want.
            val all = bundle?.let { found ->
                found.recipes.map { it.dish.id } + found.collections.map { COLLECTION + it.name } +
                    found.places.map { PLACE + it.name }
            }.orEmpty().toSet()
            state.value = ImportFileUiState(loading = false, bundle = bundle, chosen = all, added = null)
        }
    }

    /** Keeps the thing of [key] in the import, or takes it out. */
    fun onToggle(key: String) {
        state.update { it.copy(chosen = if (key in it.chosen) it.chosen - key else it.chosen + key) }
    }

    /** « Importer »: adds what the user kept. */
    fun onImport() {
        val current = state.value
        current.bundle?.let { bundle ->
            viewModelScope.launch {
                val added = files.import(
                    bundle = bundle,
                    dishIds = current.chosen.filterNot { it.startsWith(COLLECTION) || it.startsWith(PLACE) }.toSet(),
                    collections = current.chosen.filter {
                        it.startsWith(COLLECTION)
                    }.map { it.removePrefix(COLLECTION) }.toSet(),
                    places = current.chosen.filter { it.startsWith(PLACE) }.map { it.removePrefix(PLACE) }.toSet(),
                )
                state.update { it.copy(added = added) }
            }
        }
    }

    companion object {
        /** Returns the key of the collection [name] in the set of what the user keeps. */
        fun collectionKey(name: String) = COLLECTION + name

        /** Returns the key of the place [name] in the set of what the user keeps. */
        fun placeKey(name: String) = PLACE + name
    }
}
