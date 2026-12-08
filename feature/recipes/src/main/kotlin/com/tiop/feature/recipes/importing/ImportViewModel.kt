package com.tiop.feature.recipes.importing

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tiop.core.data.importing.ImportOutcome
import dagger.hilt.android.lifecycle.HiltViewModel
import java.net.URI
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

// Navigation keeps the arguments of [com.tiop.feature.recipes.ImportRoute] under the names of its properties.
private const val LINK_KEY = "link"
private const val IMAGE_KEY = "imageUri"

// The import started for this screen, kept when the screen is created again, such as after turning the phone.
private const val WORK_ID_KEY = "workId"

/** « Importer une recette »: starts the import of the link or the photo once, then follows its steps. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ImportViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val runner: ImportRunner,
) : ViewModel() {
    private val link = savedStateHandle.get<String>(LINK_KEY)
    private val kind = when {
        link == null -> ImportKind.Photo
        "youtu" in link -> ImportKind.Video
        else -> ImportKind.Page
    }
    private val origin = link?.let { URI(it).host?.removePrefix("www.") }

    // A photo that cannot be read, or nothing to import: the import never starts.
    private val unreadable = MutableStateFlow(false)

    val uiState: StateFlow<ImportUiState> = savedStateHandle.getStateFlow<String?>(WORK_ID_KEY, null)
        .flatMapLatest { id -> id?.let { runner.progressOf(it) } ?: flowOf(null) }
        .combine(unreadable) { progress, failed ->
            ImportUiState(
                kind = kind,
                origin = origin,
                reached = progress?.reached.orEmpty(),
                outcome = progress?.outcome ?: ImportOutcome.NotARecipe.takeIf { failed },
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            ImportUiState(kind = kind, origin = origin, reached = emptyList(), outcome = null),
        )

    init {
        if (savedStateHandle.get<String>(WORK_ID_KEY) == null) start()
    }

    /** « Réessayer »: imports the same link or photo again. */
    fun onRetry() {
        start()
    }

    /** Starts the import of the link or the photo of the route, and remembers it. */
    private fun start() {
        viewModelScope.launch {
            val id = runner.start(ImportRequest(link = link, imageUri = savedStateHandle.get<String>(IMAGE_KEY)))
            unreadable.value = id == null
            id?.let { savedStateHandle[WORK_ID_KEY] = it }
        }
    }
}
