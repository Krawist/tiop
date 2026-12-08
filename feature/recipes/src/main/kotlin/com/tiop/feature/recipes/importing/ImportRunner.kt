package com.tiop.feature.recipes.importing

import kotlinx.coroutines.flow.Flow

/** Runs one import at a time in the background, so that it goes on when the user leaves its screen. */
internal interface ImportRunner {
    /** Starts importing the [request], in place of an import still running; returns the ID of the import. */
    suspend fun start(request: ImportRequest): String?

    /** Where the import [id] stands, again at each step; `null` while it is not known. */
    fun progressOf(id: String): Flow<ImportProgress?>
}
