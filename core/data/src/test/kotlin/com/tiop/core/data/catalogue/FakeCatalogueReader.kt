package com.tiop.core.data.catalogue

/** A [CatalogueReader] that reads the given [text]; `null` when the app ships no catalogue. */
internal class FakeCatalogueReader(private val text: String?) : CatalogueReader {
    override suspend fun read() = text
}
