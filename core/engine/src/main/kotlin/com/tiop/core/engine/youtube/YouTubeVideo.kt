package com.tiop.core.engine.youtube

import java.time.Instant

/**
 * A video of a channel, as its RSS feed gives it.
 *
 * @property id Its video ID, such as « dQw4w9WgXcQ ».
 * @property channelId The channel that published it.
 * @property title Its title.
 * @property description Its description; empty when the feed gives none.
 * @property publishedAt When it was published.
 * @property thumbnailUrl Its picture; `null` when the feed gives none.
 */
data class YouTubeVideo(
    val id: String,
    val channelId: String,
    val title: String,
    val description: String,
    val publishedAt: Instant,
    val thumbnailUrl: String?,
) {
    /** Its page on YouTube. */
    val url: String get() = "https://www.youtube.com/watch?v=$id"
}
