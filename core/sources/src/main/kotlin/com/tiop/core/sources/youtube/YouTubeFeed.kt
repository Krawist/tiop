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
}
