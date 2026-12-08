package com.tiop.feature.recipes.sharing

/** Reads the file a friend sent, from the address Android gives. */
internal interface SharedFileReader {
    /** Returns the text of the file at [uri]; `null` when it cannot be read. */
    suspend fun read(uri: String): String?
}
