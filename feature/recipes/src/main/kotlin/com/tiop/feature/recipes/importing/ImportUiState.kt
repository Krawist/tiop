package com.tiop.feature.recipes.importing

import com.tiop.core.data.importing.ImportOutcome
import com.tiop.core.data.importing.ImportStep

/**
 * What « Importer une recette » shows.
 *
 * @property kind What is imported.
 * @property origin Where it comes from, such as « youtu.be » or « cuisine.cm »; `null` for a photo.
 * @property reached The steps reached so far.
 * @property outcome How the import ended; `null` while it runs.
 */
internal data class ImportUiState(
    val kind: ImportKind,
    val origin: String?,
    val reached: List<ImportStep>,
    val outcome: ImportOutcome?,
)
