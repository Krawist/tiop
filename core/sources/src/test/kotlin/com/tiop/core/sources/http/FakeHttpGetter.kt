package com.tiop.core.sources.http

import java.io.IOException

/** An [HttpGetter] that answers the [pages] by address and fails for the others. */
internal class FakeHttpGetter(private val pages: Map<String, String>) : HttpGetter {
    /** The addresses read, in order. */
    val requested = mutableListOf<String>()

    override suspend fun get(url: String): String {
        requested += url
        return pages[url] ?: throw IOException("No page for $url")
    }
}
