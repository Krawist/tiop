package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * A video Tiop already looked at, so it is never read twice.
 *
 * @property id Its video ID.
 * @property channelId The channel that published it.
 * @property seenAt When Tiop looked at it.
 * @property dishId The recipe it gave; `null` when it is not a recipe or was not read.
 */
@Entity(tableName = "youtube_videos")
internal data class YouTubeVideoEntity(
    @PrimaryKey val id: String,
    val channelId: String,
    val seenAt: Instant,
    val dishId: String?,
)
