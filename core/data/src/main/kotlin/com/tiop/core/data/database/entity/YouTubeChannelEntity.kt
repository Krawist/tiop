package com.tiop.core.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tiop.core.engine.youtube.ChannelRole

/**
 * A YouTube channel the user follows, or followed.
 *
 * @property id Its channel ID.
 * @property userId Identifier of the user.
 * @property name Its name.
 * @property role What Tiop takes from it.
 * @property isDefault Whether it came with the app.
 * @property removed Whether the user removed it: kept so that an update never adds it back.
 */
@Entity(tableName = "youtube_channels")
internal data class YouTubeChannelEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val role: ChannelRole,
    val isDefault: Boolean,
    val removed: Boolean,
)
