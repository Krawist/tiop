package com.tiop.tools.catalogue

import com.tiop.core.sources.http.HttpGetter
import java.io.File
import java.security.MessageDigest

/**
 * An [HttpGetter] that keeps each answer of the [http] in the [directory], and reads it from there the next time: a
 * new build does not ask the same question again.
 */
internal class CachedHttpGetter(private val http: HttpGetter, private val directory: File) : HttpGetter {
    override suspend fun get(url: String): String {
        val file = File(directory, "${hashOf(url)}.json")
        return if (file.exists()) {
            file.readText()
        } else {
            http.get(url).also { answer ->
                directory.mkdirs()
                file.writeText(answer)
            }
        }
    }

    /** Returns the SHA-256 of [url] in hexadecimal, a file name that stands for it. */
    private fun hashOf(url: String): String =
        MessageDigest.getInstance("SHA-256").digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
}
