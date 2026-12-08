package com.tiop.core.data.youtube

import com.tiop.core.data.database.LOCAL_USER_ID
import com.tiop.core.data.database.dao.YouTubeDao
import com.tiop.core.data.database.entity.YouTubeChannelEntity
import com.tiop.core.data.database.entity.YouTubeVideoEntity
import com.tiop.core.engine.youtube.YouTubeChannel
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default implementation for [ChannelRepository]. */
@Singleton
internal class ChannelRepositoryImpl @Inject constructor(private val dao: YouTubeDao) : ChannelRepository {
    override val channels: Flow<List<YouTubeChannel>> =
        dao.observeChannels(LOCAL_USER_ID).map { channels -> channels.map { it.toChannel() } }

    override suspend fun save(channel: YouTubeChannel) {
        dao.saveChannel(channel.copy(removed = false).toEntity())
    }

    override suspend fun addDefaults(channels: Collection<YouTubeChannel>) {
        dao.insertNewChannels(channels.map { it.toEntity() })
    }

    override suspend fun remove(id: String) {
        dao.removeChannel(id)
    }

    override suspend fun seenIds(channelId: String): Set<String> = dao.seenIds(channelId).toSet()

    override suspend fun markSeen(channelId: String, dishIds: Map<String, String?>, at: Instant) {
        dao.saveVideos(
            dishIds.map { (videoId, dishId) ->
                YouTubeVideoEntity(id = videoId, channelId = channelId, seenAt = at, dishId = dishId)
            },
        )
    }

    override fun recipesSince(since: Instant): Flow<Map<String, Int>> =
        dao.observeRecipesSince(since).map { videos -> videos.groupingBy { it.channelId }.eachCount() }
}

/** Reads this stored channel and creates its [YouTubeChannel]. */
private fun YouTubeChannelEntity.toChannel() =
    YouTubeChannel(id = id, name = name, role = role, isDefault = isDefault, removed = removed)

/** Reads this channel and creates the [YouTubeChannelEntity] that stores it for the local user. */
private fun YouTubeChannel.toEntity() = YouTubeChannelEntity(
    id = id,
    userId = LOCAL_USER_ID,
    name = name,
    role = role,
    isDefault = isDefault,
    removed = removed,
)
