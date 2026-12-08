package com.tiop.core.sources.share

/** Writes and reads the Tiop files users send each other. */
interface ShareCodec {
    /** Returns the JSON text of the [bundle]. */
    fun write(bundle: SharedBundle): String

    /** Reads the JSON [text] of a Tiop file; `null` when it is not one. */
    fun read(text: String): SharedBundle?
}
