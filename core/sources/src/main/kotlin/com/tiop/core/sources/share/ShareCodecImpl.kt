package com.tiop.core.sources.share

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

// Unknown keys are ignored so that an older app reads the file of a newer one; nulls are left out.
private val ShareJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/** Default implementation for [ShareCodec]. */
@Singleton
class ShareCodecImpl @Inject constructor() : ShareCodec {
    override fun write(bundle: SharedBundle): String = ShareJson.encodeToString(bundle)

    override fun read(text: String): SharedBundle? = try {
        ShareJson.decodeFromString<SharedBundle>(text)
    } catch (e: SerializationException) {
        System.err.println("Not a Tiop file: ${e.message}")
        null
    } catch (e: IllegalArgumentException) {
        System.err.println("Not a Tiop file: ${e.message}")
        null
    }
}
