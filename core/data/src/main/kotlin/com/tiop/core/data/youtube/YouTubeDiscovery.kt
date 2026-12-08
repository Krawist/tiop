package com.tiop.core.data.youtube

import com.tiop.core.engine.youtube.YouTubeChannel

/** Reads the new recipe videos of the YouTube channels the user follows. */
interface YouTubeDiscovery {
    /**
     * Adds the default channels never added before, then reads the new videos of each channel of recipes: the likely
     * recipes are read by Gemini when a key is saved and kept aside as discovered recipes. A channel that cannot be
     * read is left for the next time.
     */
    suspend fun refresh()

    /** Adds the default channels never added before: a default channel the user removed stays removed. */
    suspend fun addDefaultChannels()

    /** Finds the channel of what the user pasted (a link or a handle) and follows it. Returns it, or `null`. */
    suspend fun addChannel(text: String): YouTubeChannel?
}
