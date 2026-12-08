package com.tiop.core.sources.http

import java.io.IOException

/**
 * The server answered « 429 Too Many Requests »: the request may be tried again later.
 *
 * @property retryAfterMillis How long the server asks to wait before trying again; `null` when it does not say.
 */
internal class TooManyRequestsException(url: String, val retryAfterMillis: Long?) : IOException("HTTP 429 for $url")
