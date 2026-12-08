package com.tiop.core.engine.youtube

/**
 * A YouTube channel Tiop follows for recipes or places.
 *
 * @property id Its channel ID, such as « UCxxxx », which its RSS feed is read by.
 * @property name Its name, as YouTube shows it.
 * @property role What Tiop takes from it.
 * @property isDefault Whether it comes with the app; a default channel the user removed is never added back.
 * @property removed Whether the user removed it: kept to remember it, never read.
 */
data class YouTubeChannel(
    val id: String,
    val name: String,
    val role: ChannelRole,
    val isDefault: Boolean,
    val removed: Boolean,
)
