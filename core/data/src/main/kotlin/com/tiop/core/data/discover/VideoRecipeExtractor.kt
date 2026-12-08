package com.tiop.core.data.discover

import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.youtube.YouTubeVideo

/** Reads a recipe in a video, with a model that watches it. */
interface VideoRecipeExtractor {
    /** Returns whether videos can be read: a Gemini key is saved. */
    suspend fun canRead(): Boolean

    /**
     * Has the [video] of the channel [channelName] watched and returns the recipe it shows, with its ingredients and
     * steps. Returns `null` when the video is not a recipe, when no Gemini key is saved, or when Gemini cannot answer.
     */
    suspend fun extract(video: YouTubeVideo, channelName: String): RawRecipe?
}
