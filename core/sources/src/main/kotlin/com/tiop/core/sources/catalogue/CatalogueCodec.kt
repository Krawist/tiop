package com.tiop.core.sources.catalogue

/** Writes and reads the base catalogue file, `catalogue/catalogue-v<N>.json` in the app's assets. */
interface CatalogueCodec {
    /** Reads the JSON [text] of the catalogue file and creates its [Catalogue]. */
    fun read(text: String): Catalogue

    /** Returns the JSON text of the [catalogue]. */
    fun write(catalogue: Catalogue): String
}
