package com.tiop.core.sources.youtube

import com.tiop.core.engine.youtube.YouTubeVideo

/** Reads YouTube channels through their public RSS feeds, which cost no quota of the YouTube API. */
interface YouTubeFeed {
    /** Returns the latest videos of the channel [channelId], the newest first; throws an `IOException` when offline. */
    suspend fun videos(channelId: String): List<YouTubeVideo>

    /**
     * Finds the channel of what the user pasted: a link to the channel or one of its videos, a handle such as
     * « @CookingWithClaudy », or a channel ID. Returns `null` when no channel is found.
     */
    suspend fun find(text: String): FoundChannel?

    /** Returns whether [link] is a link to a YouTube video: a watch page, a short link or a short. */
    fun isVideoLink(link: String): Boolean

    /**
     * Reads the YouTube video at [link] through oEmbed, which needs no key; `null` when it is not a video link. Throws
     * an `IOException` when YouTube cannot be reached.
     */
    suspend fun shared(link: String): SharedVideo?
}
