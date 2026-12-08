package com.tiop.core.sources.http

/** Reads the text of a web address, for the recipe sources. */
interface HttpGetter {
    /** Returns the body of [url] read with GET; throws an [java.io.IOException] when it cannot be read. */
    suspend fun get(url: String): String
}
