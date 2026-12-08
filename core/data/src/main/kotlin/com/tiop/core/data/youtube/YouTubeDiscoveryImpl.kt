package com.tiop.core.data.youtube

import android.util.Log
import com.tiop.core.data.discover.RecipeDiscovery
import com.tiop.core.data.discover.VideoRecipeExtractor
import com.tiop.core.engine.source.RawRecipe
import com.tiop.core.engine.youtube.ChannelRole
import com.tiop.core.engine.youtube.VideoRules
import com.tiop.core.engine.youtube.YouTubeChannel
import com.tiop.core.engine.youtube.YouTubeVideo
import com.tiop.core.sources.youtube.YouTubeFeed
import java.io.IOException
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

// A channel read for the first time gives its few newest videos only: the older ones are not new to anyone.
private const val FIRST_READ_VIDEOS = 3
private const val TAG = "YouTubeDiscovery"

// The channels Tiop starts with, which the user can remove.
private val DefaultChannels = listOf(
    YouTubeChannel(
        id = "UCABJYRw_1sOwpxK-f4bI3zg",
        name = "Cooking With Claudy",
        role = ChannelRole.Meals,
        isDefault = true,
        removed = false,
    ),
    YouTubeChannel(
        id = "UC-izX-l01iPFN3ycEiaKe3A",
        name = "Noelia's Cooking",
        role = ChannelRole.Meals,
        isDefault = true,
        removed = false,
    ),
    YouTubeChannel(
        id = "UCiq8sdtkxlzjkpx3fBiXqqw",
        name = "Il était une fois la pâtisserie",
        role = ChannelRole.Desserts,
        isDefault = true,
        removed = false,
    ),
    YouTubeChannel(
        id = "UCM88mgLrv1kzNaClJ0b9PnQ",
        name = "Melo Aleau",
        role = ChannelRole.Places,
        isDefault = true,
        removed = false,
    ),
)

/** Default implementation for [YouTubeDiscovery]. */
@Singleton
internal class YouTubeDiscoveryImpl @Inject constructor(
    private val feed: YouTubeFeed,
    private val channels: ChannelRepository,
    private val rules: VideoRules,
    private val extractor: VideoRecipeExtractor,
    private val discovery: RecipeDiscovery,
    private val clock: Clock,
) : YouTubeDiscovery {
    override suspend fun refresh() {
        addDefaultChannels()
        // A channel of places gives places for « Carte », not recipes: it is not read here.
        channels.channels.first().filter { it.role != ChannelRole.Places }.forEach { channel ->
            try {
                readNewVideos(channel)
            } catch (e: IOException) {
                Log.w(TAG, "${channel.name} cannot be read", e)
            }
        }
    }

    override suspend fun addDefaultChannels() {
        channels.addDefaults(DefaultChannels)
    }

    override suspend fun addChannel(text: String): YouTubeChannel? = feed.find(text)?.let { found ->
        YouTubeChannel(id = found.id, name = found.name, role = ChannelRole.Meals, isDefault = false, removed = false)
            .also { channels.save(it) }
    }

    /** Reads the videos of the [channel] not seen yet, keeps aside the recipes among them, and remembers them all. */
    private suspend fun readNewVideos(channel: YouTubeChannel) {
        val seen = channels.seenIds(channel.id)
        val videos = feed.videos(channel.id).filter { it.id !in seen }
        val read = if (seen.isEmpty()) videos.take(FIRST_READ_VIDEOS) else videos
        val dishIds = videos.associate { video ->
            video.id to read.takeIf { video in it && rules.isLikelyRecipe(video) }?.let { recipeOf(video, channel) }
        }
        channels.markSeen(channelId = channel.id, dishIds = dishIds, at = clock.instant())
    }

    /**
     * Reads the recipe of the [video] of the [channel], with Gemini when a key is saved, or keeps its title, its
     * description and its link; keeps it aside and returns its dish, or `null` when Gemini says it is not a recipe.
     */
    private suspend fun recipeOf(video: YouTubeVideo, channel: YouTubeChannel): String? {
        // With a key, a video Gemini does not take for a recipe is left out; without one, its text is kept.
        val recipe = if (extractor.canRead()) {
            extractor.extract(video = video, channelName = channel.name)
        } else {
            withoutModel(video, channel)
        }
        return recipe?.let { discovery.setAside(it.copy(category = categoryOf(channel) ?: it.category)) }
    }

    /** Returns the recipe Tiop keeps of the [video] without a model: its title, description and link, no lines. */
    private fun withoutModel(video: YouTubeVideo, channel: YouTubeChannel) = RawRecipe(
        source = SOURCE_YOUTUBE,
        externalId = video.id,
        url = video.url,
        name = video.title,
        servings = null,
        totalMinutes = null,
        ingredients = emptyList(),
        steps = listOfNotNull(video.description.takeIf { it.isNotBlank() }),
        area = null,
        category = null,
        tags = emptySet(),
        photoUrl = video.thumbnailUrl,
        videoUrl = video.url,
        licence = null,
        attribution = channel.name,
        revision = null,
    )

    /** Returns the kind of the recipes of the [channel]: « Dessert » for a channel of desserts, else `null`. */
    private fun categoryOf(channel: YouTubeChannel): String? = "Dessert".takeIf { channel.role == ChannelRole.Desserts }

    private companion object {
        const val SOURCE_YOUTUBE = "youtube"
    }
}
