package com.tiop.core.data.youtube

import com.tiop.core.engine.youtube.YouTubeChannel
import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** Keeps the YouTube channels the user follows and the videos Tiop already looked at. */
interface ChannelRepository {
    /** The channels followed, by name, again after each change. */
    val channels: Flow<List<YouTubeChannel>>

    /** Saves the [channel], following it again when the user had removed it. */
    suspend fun save(channel: YouTubeChannel)

    /** Saves the default [channels] never kept before: a default channel the user removed stays removed. */
    suspend fun addDefaults(channels: Collection<YouTubeChannel>)

    /** Stops following the channel [id]. */
    suspend fun remove(id: String)

    /** Returns the IDs of the videos of the channel [channelId] Tiop already looked at. */
    suspend fun seenIds(channelId: String): Set<String>

    /**
     * Remembers the videos of the channel [channelId] looked at, at [at], each with the recipe it gave, or `null` when
     * it gave none.
     */
    suspend fun markSeen(channelId: String, dishIds: Map<String, String?>, at: Instant)

    /** How many recipes each channel gave since [since], by channel ID, again after each change. */
    fun recipesSince(since: Instant): Flow<Map<String, Int>>
}
