package com.tiop.core.sources.catalogue

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

// Unknown keys are ignored so that an older app reads a newer catalogue; nulls are left out to keep the file small.
private val CatalogueJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/** Default implementation for [CatalogueCodec]. Public so that the app's Hilt modules and the tools can use it. */
@Singleton
class CatalogueCodecImpl @Inject constructor() : CatalogueCodec {
    override fun read(text: String): Catalogue = CatalogueJson.decodeFromString(text)

    override fun write(catalogue: Catalogue): String = CatalogueJson.encodeToString(catalogue)
}
