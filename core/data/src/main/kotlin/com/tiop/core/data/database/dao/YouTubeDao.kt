package com.tiop.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tiop.core.data.database.entity.YouTubeChannelEntity
import com.tiop.core.data.database.entity.YouTubeVideoEntity
import java.time.Instant
import kotlinx.coroutines.flow.Flow

/** The YouTube channels and the videos Tiop looked at. */
@Dao
internal interface YouTubeDao {
    /** The channels of [userId] not removed, by name, again after each change. */
    @Query("SELECT * FROM youtube_channels WHERE userId = :userId AND removed = 0 ORDER BY name")
    fun observeChannels(userId: String): Flow<List<YouTubeChannelEntity>>

    /** Saves the [channel], replacing what was kept of it. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveChannel(channel: YouTubeChannelEntity)

    /** Saves the [channels] not kept yet; those kept, removed ones included, stay as they are. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNewChannels(channels: List<YouTubeChannelEntity>)

    /** Marks the channel [id] as removed. */
    @Query("UPDATE youtube_channels SET removed = 1 WHERE id = :id")
    suspend fun removeChannel(id: String)

    /** Returns the IDs of the videos of the channel [channelId] already looked at. */
    @Query("SELECT id FROM youtube_videos WHERE channelId = :channelId")
    suspend fun seenIds(channelId: String): List<String>

    /** Saves the [videos] looked at. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVideos(videos: List<YouTubeVideoEntity>)

    /** The videos that gave a recipe since [since], by channel ID, again after each change. */
    @Query("SELECT * FROM youtube_videos WHERE dishId IS NOT NULL AND seenAt >= :since")
    fun observeRecipesSince(since: Instant): Flow<List<YouTubeVideoEntity>>
}
