package com.tiop.feature.recipes.sharing

import com.tiop.core.sources.share.SharedBundle

/**
 * What « Un partage » shows: the content of a Tiop file a friend sent.
 *
 * @property loading Whether the file is still being read.
 * @property bundle What the file holds; `null` when it is not a Tiop file.
 * @property chosen What the user keeps: dish IDs, then collection and place names.
 * @property added How many things the import added; `null` before it.
 */
internal data class ImportFileUiState(
    val loading: Boolean,
    val bundle: SharedBundle?,
    val chosen: Set<String>,
    val added: Int?,
)
