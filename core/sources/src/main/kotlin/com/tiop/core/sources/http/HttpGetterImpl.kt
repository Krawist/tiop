package com.tiop.core.sources.http

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Default implementation for [HttpGetter], on [HttpURLConnection], which both Android and the JVM have. Requests are
 * spaced by [spacingMillis] so a crawl stays gentle with free services. A failed one is tried again twice, and one the
 * server refuses as too many (« 429 ») up to five times, waiting as long as the server asks.
 */
@Singleton
class HttpGetterImpl(private val spacingMillis: Long) : HttpGetter {
    @Inject
    constructor() : this(spacingMillis = DEFAULT_SPACING_MILLIS)

    private val turn = Mutex()

    override suspend fun get(url: String): String = turn.withLock {
        delay(spacingMillis)
        retrying { read(url) }
    }

    /**
     * Runs [request], again after an [attempt] that failed, waiting longer each time: up to [RETRIES] times, or
     * [THROTTLED_RETRIES] times when the server said there were too many requests.
     */
    private suspend fun retrying(attempt: Int = 0, request: suspend () -> String): String = try {
        request()
    } catch (e: TooManyRequestsException) {
        if (attempt >= THROTTLED_RETRIES) throw e
        delay(e.retryAfterMillis ?: (THROTTLED_WAIT_MILLIS shl attempt))
        retrying(attempt = attempt + 1, request = request)
    } catch (e: IOException) {
        if (attempt >= RETRIES) throw e
        delay(spacingMillis * (attempt + 2))
        retrying(attempt = attempt + 1, request = request)
    }

    /** Returns the body of [url], or throws when the server answers with an error. */
    private suspend fun read(url: String): String = withContext(Dispatchers.IO) {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("User-Agent", USER_AGENT)
            val status = connection.responseCode
            if (status == TOO_MANY_REQUESTS) {
                val seconds = connection.getHeaderField("Retry-After")?.toLongOrNull()
                throw TooManyRequestsException(url = url, retryAfterMillis = seconds?.times(MILLIS_PER_SECOND))
            }
            if (status !in SUCCESS) throw IOException("HTTP $status for $url")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val DEFAULT_SPACING_MILLIS = 300L
        const val RETRIES = 2
        const val THROTTLED_RETRIES = 5

        // Without « Retry-After », a refused request waits 5 s, then 10, 20, 40 and 80.
        const val THROTTLED_WAIT_MILLIS = 5_000L
        const val TOO_MANY_REQUESTS = 429
        const val MILLIS_PER_SECOND = 1_000L
        const val TIMEOUT_MILLIS = 20_000
        const val USER_AGENT = "Tiop/0.1 (personal recipe app)"
        val SUCCESS = 200..299
    }
}
