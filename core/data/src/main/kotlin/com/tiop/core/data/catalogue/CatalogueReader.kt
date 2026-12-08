package com.tiop.core.data.catalogue

/** Reads the base catalogue the app ships. */
internal interface CatalogueReader {
    /** Returns the JSON text of the newest catalogue the app ships, or `null` when it ships none. */
    suspend fun read(): String?
}
