package com.tiop.core.sources.youtube

import com.tiop.core.engine.youtube.YouTubeVideo
import com.tiop.core.sources.http.HttpGetter
import java.io.IOException
import java.net.URLEncoder
import java.time.Instant
import java.time.OffsetDateTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val FEED_URL = "https://www.youtube.com/feeds/videos.xml?channel_id="
private const val SITE_URL = "https://www.youtube.com/"

private val ChannelId = Regex("""UC[\w-]{22}""")
private val Handle = Regex("""@[\w.\-]{3,30}""")

// In a channel or a video page, the channel it belongs to: its canonical link, or its ID in the page data.
private val PageChannel = Regex(
    """<link rel="canonical" href="https://www\.youtube\.com/channel/(UC[\w-]{22})"""" +
        """|"(?:channelId|externalId)":"(UC[\w-]{22})"""",
)

// The video ID in a watch page, a short link or a short: « watch?v=ID », « youtu.be/ID », « shorts/ID ».
private val VideoId = Regex("""(?:youtube\.com/watch\?(?:.*&)?v=|youtu\.be/|youtube\.com/shorts/)([\w-]{11})""")

private val Entry = Regex("""<entry>(.*?)</entry>""", RegexOption.DOT_MATCHES_ALL)

/** Default implementation for [YouTubeFeed], over [http]. */
class YouTubeFeedImpl(private val http: HttpGetter) : YouTubeFeed {
    override suspend fun videos(channelId: String): List<YouTubeVideo> =
        Entry.findAll(http.get(FEED_URL + channelId)).mapNotNull { videoOf(it.groupValues[1], channelId) }.toList()

    override suspend fun find(text: String): FoundChannel? {
        val pasted = text.trim()
        val id = ChannelId.find(pasted)?.value ?: pageOf(pasted)?.let { page ->
            PageChannel.find(page)?.groupValues?.drop(1)?.firstOrNull { it.isNotEmpty() }
        }
        return id?.let { channel ->
            try {
                tagOf(http.get(FEED_URL + channel), "title")?.let { FoundChannel(id = channel, name = it) }
            } catch (e: IOException) {
                // A channel without a feed is not one Tiop can follow.
                System.err.println("YouTube: no feed for $channel (${e.message})")
                null
            }
        }
    }

    override fun isVideoLink(link: String): Boolean = VideoId.containsMatchIn(link)

    override suspend fun shared(link: String): SharedVideo? = VideoId.find(link)?.groupValues?.get(1)?.let { id ->
        val url = "https://www.youtube.com/watch?v=$id"
        val oEmbed = Json.parseToJsonElement(
            http.get("${SITE_URL}oembed?format=json&url=" + URLEncoder.encode(url, Charsets.UTF_8)),
        ).jsonObject
        SharedVideo(
            video = YouTubeVideo(
                id = id,
                channelId = "",
                title = oEmbed["title"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                description = "",
                publishedAt = Instant.EPOCH,
                thumbnailUrl = oEmbed["thumbnail_url"]?.jsonPrimitive?.contentOrNull,
            ),
            channelName = oEmbed["author_name"]?.jsonPrimitive?.contentOrNull ?: "YouTube",
        )
    }

    /** Returns the page of YouTube that [pasted] names, a link or a handle, or `null` when it names none. */
    private suspend fun pageOf(pasted: String): String? {
        val url = when {
            pasted.startsWith("http") && "youtu" in pasted -> pasted
            else -> Handle.find(pasted)?.value?.let { "$SITE_URL@" + URLEncoder.encode(it.drop(1), Charsets.UTF_8) }
        }
        return url?.let {
            try {
                http.get(it)
            } catch (e: IOException) {
                System.err.println("YouTube: $it cannot be read (${e.message})")
                null
            }
        }
    }
}

/** Reads one entry of a feed and creates its [YouTubeVideo] of the channel [channelId]; `null` without an ID. */
private fun videoOf(entry: String, channelId: String): YouTubeVideo? = tagOf(entry, "yt:videoId")?.let { id ->
    YouTubeVideo(
        id = id,
        channelId = channelId,
        title = tagOf(entry, "title").orEmpty(),
        description = tagOf(entry, "media:description").orEmpty(),
        publishedAt = tagOf(entry, "published")?.let { OffsetDateTime.parse(it).toInstant() } ?: Instant.EPOCH,
        thumbnailUrl = Regex("""<media:thumbnail url="([^"]+)"""").find(entry)?.groupValues?.get(1),
    )
}

/** Returns the text of the first element [tag] of [xml], its entities read; `null` when there is none. */
private fun tagOf(xml: String, tag: String): String? =
    Regex("""<$tag(?:\s[^>]*)?>(.*?)</$tag>""", RegexOption.DOT_MATCHES_ALL)
        .find(xml)
        ?.groupValues
        ?.get(1)
        ?.let(::unescape)

/** Returns [text] with the entities of XML read, such as « &amp; » for « & ». */
private fun unescape(text: String): String = text
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace("&quot;", "\"")
    .replace("&#39;", "'")
    .replace("&apos;", "'")
    .replace("&amp;", "&")
