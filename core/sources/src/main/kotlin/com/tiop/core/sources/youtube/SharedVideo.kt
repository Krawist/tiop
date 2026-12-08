package com.tiop.core.sources.youtube

import com.tiop.core.engine.youtube.YouTubeVideo

/**
 * A YouTube video the user shared to Tiop.
 *
 * @property video The video, without its description and date, which oEmbed does not give.
 * @property channelName The name of its channel.
 */
data class SharedVideo(val video: YouTubeVideo, val channelName: String)
