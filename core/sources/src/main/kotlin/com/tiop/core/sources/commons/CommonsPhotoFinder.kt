package com.tiop.core.sources.commons

import com.tiop.core.engine.model.PhotoCredit
import com.tiop.core.sources.http.HttpGetter
import java.net.URLEncoder

private const val API = "https://commons.wikimedia.org/w/api.php"
private const val FILE_NAMESPACE = 6
private const val RESULTS = 20
private const val WIDTH = 800

// The image types an app shows without converting them.
private val ImageTypes = setOf("image/jpeg", "image/png", "image/webp")

// Who a photo is credited to when its page does not name its author.
private const val UNKNOWN_AUTHOR = "Wikimedia Commons"

/**
 * [PhotoFinder] on Wikimedia Commons, through its API: the JPEG, PNG and WebP files under a free licence (CC0, public
 * domain, CC BY, CC BY-SA), with their author and licence. A file whose title names the dish comes before one whose
 * description only does, then the search's order decides. The files whose page is one of [refused], seen to show
 * something else than the dish, are never taken.
 */
class CommonsPhotoFinder(private val http: HttpGetter, private val refused: Set<String>) : PhotoFinder {
    override suspend fun find(names: Collection<String>): FoundPhoto? = names.firstNotNullOfOrNull { photoNamed(it) }

    /** Searches Commons for [name] and returns the best free photo that shows the dish. */
    private suspend fun photoNamed(name: String): FoundPhoto? = commonsFilesOf(http.get(searchUrl(name)))
        .filter { it.mime in ImageTypes && isFreeLicence(it.licence) && it.pageUrl !in refused }
        .filter { showsDish(title = it.title, description = it.description, name = name) }
        .sortedWith(compareBy({ !namesDish(text = it.title, name = name) }, { it.rank }))
        .firstOrNull()
        ?.let { file ->
            FoundPhoto(
                url = file.imageUrl,
                credit = PhotoCredit(
                    author = file.author ?: UNKNOWN_AUTHOR,
                    licence = file.licence,
                    url = file.pageUrl,
                ),
            )
        }

    /** Returns the address of a search of the image files named like [name], with their image and credit. */
    private fun searchUrl(name: String): String = "$API?action=query&format=json&formatversion=2" +
        "&generator=search&gsrnamespace=$FILE_NAMESPACE&gsrlimit=$RESULTS" +
        "&gsrsearch=${encode("$name filetype:bitmap")}" +
        "&prop=imageinfo&iiprop=${encode("url|mime|extmetadata")}&iiurlwidth=$WIDTH" +
        "&iiextmetadatafilter=${encode("Artist|LicenseShortName|ImageDescription")}"

    /** Returns [text] encoded for an address. */
    private fun encode(text: String): String = URLEncoder.encode(text, Charsets.UTF_8)
}
