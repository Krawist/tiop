package com.tiop.core.data.youtube

import com.tiop.core.engine.youtube.YouTubeChannel
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A [ChannelRepository] in memory, for the tests of other modules. */
class FakeChannelRepository : ChannelRepository {
    /** Every channel kept, removed ones included, by channel ID. */
    val saved = MutableStateFlow<Map<String, YouTubeChannel>>(emptyMap())

    /** The videos looked at, video ID to the dish it gave, by channel ID. */
    val seen = mutableMapOf<String, Map<String, String?>>()

    override val channels: Flow<List<YouTubeChannel>> =
        saved.map { all -> all.values.filterNot { it.removed }.sortedBy { it.name } }

    override suspend fun save(channel: YouTubeChannel) {
        saved.value += channel.id to channel.copy(removed = false)
    }

    override suspend fun addDefaults(channels: Collection<YouTubeChannel>) {
        saved.value = channels.associateBy { it.id } + saved.value
    }

    override suspend fun remove(id: String) {
        saved.value[id]?.let { saved.value += id to it.copy(removed = true) }
    }

    override suspend fun seenIds(channelId: String): Set<String> = seen[channelId].orEmpty().keys

    override suspend fun markSeen(channelId: String, dishIds: Map<String, String?>, at: Instant) {
        seen[channelId] = seen[channelId].orEmpty() + dishIds
    }

    override fun recipesSince(since: Instant): Flow<Map<String, Int>> =
        MutableStateFlow(seen.mapValues { (_, videos) -> videos.values.count { it != null } })
}
